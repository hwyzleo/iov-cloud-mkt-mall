package net.hwyz.iov.cloud.mkt.mall.service.application.dto.cmd;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 商品新增/修改命令。
 *
 * @author hwyz_leo
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MallProductCmd {

    private String productId;

    private String title;

    private String summary;

    private Long price;

    private Long originalPrice;

    private String status;

    private Integer sortNo;

    private List<MallImageCommand> images;

    private String detailBody;

    private Integer lockVersion;

    private String operator;
}
