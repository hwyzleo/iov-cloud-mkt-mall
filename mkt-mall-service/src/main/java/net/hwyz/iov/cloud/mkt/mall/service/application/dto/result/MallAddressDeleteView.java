package net.hwyz.iov.cloud.mkt.mall.service.application.dto.result;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 地址删除结果（明确返回默认地址重设结果）。
 *
 * @author hwyz_leo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MallAddressDeleteView {

    private String addressId;

    /**
     * 删除后是否仍存在默认地址
     */
    private Boolean hasDefault;
}
