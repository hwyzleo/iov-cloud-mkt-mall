package net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.repository;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import lombok.RequiredArgsConstructor;
import net.hwyz.iov.cloud.mkt.mall.service.common.enums.ContentStatus;
import net.hwyz.iov.cloud.mkt.mall.service.domain.model.MallCategory;
import net.hwyz.iov.cloud.mkt.mall.service.domain.repository.MallCategoryRepository;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.converter.MallConverter;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.mapper.MallCategoryMapper;
import net.hwyz.iov.cloud.mkt.mall.service.infrastructure.persistence.po.MallCategoryPo;
import org.springframework.stereotype.Repository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 商城类目仓储实现。
 *
 * @author hwyz_leo
 */
@Repository
@RequiredArgsConstructor
public class MallCategoryRepositoryImpl implements MallCategoryRepository {

    private final MallCategoryMapper categoryMapper;

    @Override
    public Optional<MallCategory> findById(String categoryId) {
        return Optional.ofNullable(categoryMapper.selectOne(new QueryWrapper<MallCategoryPo>()
                        .eq("category_id", categoryId)))
                .map(MallConverter::toDomain);
    }

    @Override
    public Optional<MallCategory> findByCode(String categoryCode) {
        return Optional.ofNullable(categoryMapper.selectOne(new QueryWrapper<MallCategoryPo>()
                        .eq("category_code", categoryCode)))
                .map(MallConverter::toDomain);
    }

    @Override
    public List<MallCategory> findAll() {
        return orderBySort(categoryMapper.selectList(new QueryWrapper<MallCategoryPo>()));
    }

    @Override
    public List<MallCategory> findEnabled() {
        return orderBySort(categoryMapper.selectList(new QueryWrapper<MallCategoryPo>()
                .eq("status", ContentStatus.ENABLED.name())));
    }

    @Override
    public List<MallCategory> findByParentIds(Collection<String> parentIds) {
        if (parentIds == null || parentIds.isEmpty()) {
            return List.of();
        }
        return orderBySort(categoryMapper.selectList(new QueryWrapper<MallCategoryPo>()
                .in("parent_id", parentIds)));
    }

    @Override
    public long countChildren(String categoryId) {
        Long count = categoryMapper.selectCount(new QueryWrapper<MallCategoryPo>()
                .eq("parent_id", categoryId));
        return count == null ? 0L : count;
    }

    @Override
    public void insert(MallCategory category) {
        categoryMapper.insert(MallConverter.fromDomain(category));
    }

    @Override
    public int update(MallCategory category) {
        UpdateWrapper<MallCategoryPo> wrapper = new UpdateWrapper<>();
        wrapper.eq("category_id", category.getCategoryId())
                .set("name", category.getName())
                .set("sort_no", category.getSortNo())
                .set("status", category.getStatus() == null ? null : category.getStatus().name())
                .set("modify_by", category.getModifyBy())
                .set("modify_time", category.getModifyTime());
        return categoryMapper.update(null, wrapper);
    }

    private List<MallCategory> orderBySort(List<MallCategoryPo> pos) {
        return pos.stream()
                .sorted((left, right) -> {
                    int byLevel = Integer.compare(value(left.getLevel()), value(right.getLevel()));
                    if (byLevel != 0) {
                        return byLevel;
                    }
                    int bySort = Integer.compare(value(left.getSortNo()), value(right.getSortNo()));
                    if (bySort != 0) {
                        return bySort;
                    }
                    return String.valueOf(left.getCategoryCode())
                            .compareTo(String.valueOf(right.getCategoryCode()));
                })
                .map(MallConverter::toDomain)
                .collect(Collectors.toList());
    }

    private int value(Integer number) {
        return number == null ? 0 : number;
    }
}
