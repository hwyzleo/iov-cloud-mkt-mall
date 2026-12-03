package net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import lombok.RequiredArgsConstructor;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallAddress;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallAddressRepository;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.converter.MallConverter;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.mapper.MallAddressMapper;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallAddressPo;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 商城收货地址仓储实现。
 * <p>
 * 默认地址唯一性由数据库生成列唯一索引兜底；本实现的清空/置默认顺序由应用层事务保证。
 *
 * @author hwyz_leo
 */
@Repository
@RequiredArgsConstructor
public class MallAddressRepositoryImpl implements MallAddressRepository {

    private final MallAddressMapper addressMapper;

    @Override
    public List<MallAddress> findByUser(String userId) {
        return addressMapper.selectList(new QueryWrapper<MallAddressPo>()
                        .eq("user_id", userId)
                        .orderByDesc("is_default")
                        .orderByDesc("create_time")
                        .orderByDesc("id")).stream()
                .map(MallConverter::toDomain)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<MallAddress> findByIdAndUser(String addressId, String userId) {
        return Optional.ofNullable(addressMapper.selectOne(new QueryWrapper<MallAddressPo>()
                        .eq("address_id", addressId)
                        .eq("user_id", userId)))
                .map(MallConverter::toDomain);
    }

    @Override
    public Optional<MallAddress> findDefaultByUser(String userId) {
        return Optional.ofNullable(addressMapper.selectOne(new QueryWrapper<MallAddressPo>()
                        .eq("user_id", userId)
                        .eq("is_default", 1)))
                .map(MallConverter::toDomain);
    }

    @Override
    public Optional<MallAddress> findLatestByUser(String userId) {
        return addressMapper.selectList(new QueryWrapper<MallAddressPo>()
                        .eq("user_id", userId)
                        .orderByDesc("create_time")
                        .orderByDesc("id")
                        .last("LIMIT 1")).stream()
                .findFirst()
                .map(MallConverter::toDomain);
    }

    @Override
    public long countByUser(String userId) {
        Long count = addressMapper.selectCount(new QueryWrapper<MallAddressPo>()
                .eq("user_id", userId));
        return count == null ? 0L : count;
    }

    @Override
    public void insert(MallAddress address) {
        addressMapper.insert(MallConverter.fromDomain(address));
    }

    @Override
    public int update(MallAddress address) {
        UpdateWrapper<MallAddressPo> wrapper = new UpdateWrapper<>();
        wrapper.eq("address_id", address.getAddressId())
                .eq("user_id", address.getUserId())
                .set("receiver_name", address.getReceiverName())
                .set("phone", address.getPhone())
                .set("province", address.getProvince())
                .set("city", address.getCity())
                .set("district", address.getDistrict())
                .set("detail_address", address.getDetailAddress())
                .set("tag", address.getTag())
                .set("modify_by", address.getModifyBy())
                .set("modify_time", address.getModifyTime());
        return addressMapper.update(null, wrapper);
    }

    @Override
    public int delete(String addressId, String userId) {
        return addressMapper.delete(new QueryWrapper<MallAddressPo>()
                .eq("address_id", addressId)
                .eq("user_id", userId));
    }

    @Override
    public int clearDefault(String userId, String operator, Instant now) {
        UpdateWrapper<MallAddressPo> wrapper = new UpdateWrapper<>();
        wrapper.eq("user_id", userId)
                .eq("is_default", 1)
                .set("is_default", 0)
                .set("modify_by", operator)
                .set("modify_time", now);
        return addressMapper.update(null, wrapper);
    }

    @Override
    public int markDefault(String addressId, String userId, String operator, Instant now) {
        UpdateWrapper<MallAddressPo> wrapper = new UpdateWrapper<>();
        wrapper.eq("address_id", addressId)
                .eq("user_id", userId)
                .set("is_default", 1)
                .set("modify_by", operator)
                .set("modify_time", now);
        return addressMapper.update(null, wrapper);
    }
}
