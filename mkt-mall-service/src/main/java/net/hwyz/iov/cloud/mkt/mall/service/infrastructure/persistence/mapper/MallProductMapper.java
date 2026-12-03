package net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallProductPo;
import org.apache.ibatis.annotations.Mapper;

/**
 * MallProduct Mapper。
 *
 * @author hwyz_leo
 */
@Mapper
public interface MallProductMapper extends BaseMapper<MallProductPo> {
}
