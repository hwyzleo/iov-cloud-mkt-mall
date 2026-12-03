package net.hwyz.iov.cloud.mkt.mall.service.domain.repository;

import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallAddress;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

/**
 * 商城收货地址仓储。
 *
 * @author hwyz_leo
 */
public interface MallAddressRepository {

    /**
     * 用户地址列表（默认在前，创建时间倒序）
     *
     * @param userId CIAM 账号标识
     * @return 地址列表
     */
    List<MallAddress> findByUser(String userId);

    /**
     * 按标识与用户查询（越权视为不存在）
     *
     * @param addressId 地址业务标识
     * @param userId    CIAM 账号标识
     * @return 地址
     */
    Optional<MallAddress> findByIdAndUser(String addressId, String userId);

    /**
     * 用户默认地址
     *
     * @param userId CIAM 账号标识
     * @return 地址
     */
    Optional<MallAddress> findDefaultByUser(String userId);

    /**
     * 用户最新创建的地址
     *
     * @param userId CIAM 账号标识
     * @return 地址
     */
    Optional<MallAddress> findLatestByUser(String userId);

    /**
     * 用户地址数量
     *
     * @param userId CIAM 账号标识
     * @return 数量
     */
    long countByUser(String userId);

    /**
     * 新增地址
     *
     * @param address 地址
     */
    void insert(MallAddress address);

    /**
     * 修改地址（收货信息与标签，不含默认标记）
     *
     * @param address 地址
     * @return 影响行数
     */
    int update(MallAddress address);

    /**
     * 删除地址
     *
     * @param addressId 地址业务标识
     * @param userId    CIAM 账号标识
     * @return 影响行数
     */
    int delete(String addressId, String userId);

    /**
     * 取消用户当前默认地址
     *
     * @param userId    CIAM 账号标识
     * @param operator 操作人
     * @param now      服务端时间
     * @return 影响行数
     */
    int clearDefault(String userId, String operator, Instant now);

    /**
     * 设置默认地址
     *
     * @param addressId 地址业务标识
     * @param userId    CIAM 账号标识
     * @param operator  操作人
     * @param now       服务端时间
     * @return 影响行数
     */
    int markDefault(String addressId, String userId, String operator, Instant now);
}
