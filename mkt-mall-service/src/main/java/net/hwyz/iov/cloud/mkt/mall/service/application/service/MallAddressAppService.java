package net.hwyz.iov.cloud.mkt.mall.service.application.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.hwyz.iov.cloud.mkt.mall.service.application.assembler.MallViewAssembler;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd.MallAddressCmd;
import net.hwyz.iov.cloud.mkt.mall.service.application.dto.result.MallAddressView;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallErrorCode;
import net.hwyz.iov.cloud.mkt.mall.service.common.exception.MallException;
import net.hwyz.iov.cloud.mkt.mall.service.common.util.MallGuard;
import net.hwyz.iov.cloud.mkt.mall.service.common.util.MallIdGenerator;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallAddress;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallAddressRepository;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.Instant;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

/**
 * 商城收货地址应用服务（手机端 CRUD 与默认地址规则）。
 * <p>
 * MKT-MALL-DSN-CR-002 §3：所有接口要求登录（CIAM）；越权统一按「地址不存在」处理，
 * 不泄露他人地址；手机号存储原文、响应统一脱敏。
 *
 * @author hwyz_leo
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MallAddressAppService {

    private static final Pattern PHONE = Pattern.compile("^[0-9+\\- ]{6,20}$");

    private static final int MIN_PHONE_DIGITS = 6;

    private final MallAddressRepository addressRepository;
    private final Clock mallClock;

    /**
     * 地址列表（默认在前，手机号脱敏）
     *
     * @param accountId CIAM 账号标识
     * @return 地址列表
     */
    public List<MallAddressView> list(String accountId) {
        String userId = MallGuard.requireAccountId(accountId);
        return addressRepository.findByUser(userId).stream()
                .map(MallViewAssembler::toAddressView)
                .collect(Collectors.toList());
    }

    /**
     * 新增地址（首条自动设为默认）
     *
     * @param accountId CIAM 账号标识
     * @param cmd       命令
     * @return 地址视图
     */
    @Transactional(rollbackFor = Exception.class)
    public MallAddressView create(String accountId, MallAddressCmd cmd) {
        String userId = MallGuard.requireAccountId(accountId);
        Instant now = Instant.now(mallClock);
        boolean emptyUser = addressRepository.countByUser(userId) == 0;
        boolean wantDefault = emptyUser || Boolean.TRUE.equals(cmd.getIsDefault());
        MallAddress address = MallAddress.builder()
                .addressId(MallIdGenerator.addressId())
                .userId(userId)
                .receiverName(MallGuard.requireText(cmd.getReceiverName(), "收货人", 64))
                .phone(requirePhone(cmd.getPhone()))
                .province(MallGuard.requireText(cmd.getProvince(), "省", 64))
                .city(MallGuard.requireText(cmd.getCity(), "市", 64))
                .district(MallGuard.requireText(cmd.getDistrict(), "区/县", 64))
                .detailAddress(MallGuard.requireText(cmd.getDetailAddress(), "详细地址", 255))
                .tag(MallGuard.optionalText(cmd.getTag(), "地址标签", 16))
                .isDefault(wantDefault)
                .createBy(userId)
                .createTime(now)
                .modifyBy(userId)
                .modifyTime(now)
                .build();
        if (wantDefault && !emptyUser) {
            addressRepository.clearDefault(userId, userId, now);
        }
        try {
            addressRepository.insert(address);
        } catch (DuplicateKeyException exception) {
            throw new MallException(MallErrorCode.MALL_ADDRESS_CONFLICT,
                    "默认地址已被并发修改，请重试", exception);
        }
        log.info("商城收货地址新增成功: addressId={}, userId={}", address.getAddressId(), userId);
        return MallViewAssembler.toAddressView(address);
    }

    /**
     * 修改地址（校验归属当前用户）
     *
     * @param accountId CIAM 账号标识
     * @param addressId 地址标识
     * @param cmd       命令
     * @return 地址视图
     */
    @Transactional(rollbackFor = Exception.class)
    public MallAddressView update(String accountId, String addressId, MallAddressCmd cmd) {
        String userId = MallGuard.requireAccountId(accountId);
        String id = MallGuard.requireText(addressId, "地址标识", 64);
        MallAddress existing = requireOwnedAddress(id, userId);
        Instant now = Instant.now(mallClock);
        MallAddress updated = existing.toBuilder()
                .receiverName(MallGuard.requireText(cmd.getReceiverName(), "收货人", 64))
                .phone(requirePhone(cmd.getPhone()))
                .province(MallGuard.requireText(cmd.getProvince(), "省", 64))
                .city(MallGuard.requireText(cmd.getCity(), "市", 64))
                .district(MallGuard.requireText(cmd.getDistrict(), "区/县", 64))
                .detailAddress(MallGuard.requireText(cmd.getDetailAddress(), "详细地址", 255))
                .tag(MallGuard.optionalText(cmd.getTag(), "地址标签", 16))
                .modifyBy(userId)
                .modifyTime(now)
                .build();
        if (addressRepository.update(updated) == 0) {
            throw new MallException(MallErrorCode.MALL_ADDRESS_NOT_FOUND, "地址不存在: " + id);
        }
        boolean wantDefault = Boolean.TRUE.equals(cmd.getIsDefault());
        if (wantDefault && !existing.defaultAddress()) {
            return applyDefault(updated, userId, now);
        }
        log.info("商城收货地址修改成功: addressId={}, userId={}", id, userId);
        return MallViewAssembler.toAddressView(updated);
    }

    /**
     * 删除地址（删除默认地址后按规则重设默认）
     *
     * @param accountId CIAM 账号标识
     * @param addressId 地址标识
     * @return 删除后是否仍存在默认地址
     */
    @Transactional(rollbackFor = Exception.class)
    public boolean delete(String accountId, String addressId) {
        String userId = MallGuard.requireAccountId(accountId);
        String id = MallGuard.requireText(addressId, "地址标识", 64);
        MallAddress existing = requireOwnedAddress(id, userId);
        if (addressRepository.delete(id, userId) == 0) {
            throw new MallException(MallErrorCode.MALL_ADDRESS_NOT_FOUND, "地址不存在: " + id);
        }
        if (!existing.defaultAddress()) {
            log.info("商城收货地址删除成功: addressId={}, userId={}", id, userId);
            return addressRepository.findDefaultByUser(userId).isPresent();
        }
        Instant now = Instant.now(mallClock);
        boolean hasDefault = addressRepository.findLatestByUser(userId)
                .map(latest -> {
                    addressRepository.markDefault(latest.getAddressId(), userId, userId, now);
                    return true;
                })
                .orElse(false);
        log.info("商城默认地址删除并重设: addressId={}, userId={}, hasDefault={}", id, userId, hasDefault);
        return hasDefault;
    }

    /**
     * 设默认地址（取消原默认地址）
     *
     * @param accountId CIAM 账号标识
     * @param addressId 地址标识
     * @return 地址视图
     */
    @Transactional(rollbackFor = Exception.class)
    public MallAddressView setDefault(String accountId, String addressId) {
        String userId = MallGuard.requireAccountId(accountId);
        String id = MallGuard.requireText(addressId, "地址标识", 64);
        MallAddress existing = requireOwnedAddress(id, userId);
        if (existing.defaultAddress()) {
            return MallViewAssembler.toAddressView(existing);
        }
        Instant now = Instant.now(mallClock);
        return applyDefault(existing, userId, now);
    }

    private MallAddressView applyDefault(MallAddress address, String userId, Instant now) {
        addressRepository.clearDefault(userId, userId, now);
        try {
            if (addressRepository.markDefault(address.getAddressId(), userId, userId, now) == 0) {
                throw new MallException(MallErrorCode.MALL_ADDRESS_NOT_FOUND,
                        "地址不存在: " + address.getAddressId());
            }
        } catch (DuplicateKeyException exception) {
            throw new MallException(MallErrorCode.MALL_ADDRESS_CONFLICT,
                    "默认地址已被并发修改，请重试", exception);
        }
        MallAddress updated = address.toBuilder()
                .isDefault(true)
                .modifyBy(userId)
                .modifyTime(now)
                .build();
        log.info("商城默认地址设置成功: addressId={}, userId={}", updated.getAddressId(), userId);
        return MallViewAssembler.toAddressView(updated);
    }

    private MallAddress requireOwnedAddress(String addressId, String userId) {
        return addressRepository.findByIdAndUser(addressId, userId)
                .orElseThrow(() -> new MallException(MallErrorCode.MALL_ADDRESS_NOT_FOUND,
                        "地址不存在: " + addressId));
    }

    private String requirePhone(String phone) {
        String value = MallGuard.requireText(phone, "手机号", 32);
        if (!PHONE.matcher(value).matches()
                || value.replaceAll("[^0-9]", "").length() < MIN_PHONE_DIGITS) {
            throw new MallException(MallErrorCode.MALL_INVALID_ARGUMENT, "手机号格式不合法");
        }
        return value;
    }
}
