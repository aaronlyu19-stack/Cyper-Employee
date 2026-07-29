package cn.caijiajia.repayengine.service.query.mapper;

import cn.caijiajia.repayengine.common.vo.RepayApplyVo;
import cn.caijiajia.repayengine.repository.dto.TRepayApply;
import cn.caijiajia.repayengine.service.util.RepayCategoryConverter;
import cn.caijiajia.repayengine.util.ConvertUtils;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

/**
 * REQ-34526 RE大表治理：还款申请归档数据 DTO → Vo 映射器。
 *
 * <p>同名字段由 MapStruct 自动复制；以下三个字段需业务转换，由 {@link #afterMapping} 补填：
 * <ul>
 *   <li>repayType：String → RepayType 枚举（{@link RepayCategoryConverter#repayType(String)}）</li>
 *   <li>repayCategory：由 repayType 字符串反推（{@link RepayCategoryConverter#repayCategory(String)}）</li>
 *   <li>extInfoMap：extField JSON 字符串反序列化（{@link ConvertUtils#convertExtInfo(String)}）</li>
 * </ul>
 *
 * @author wangtaotao
 * @date 2026-04-21
 */
@Mapper
public interface RepayApplyQueryMapper {

    RepayApplyQueryMapper INSTANCE = Mappers.getMapper(RepayApplyQueryMapper.class);

    /**
     * 单条 TRepayApply → RepayApplyVo
     *
     * @param source 还款申请 DTO
     * @return 还款申请视图对象
     */
    @Mapping(target = "repayCategory", expression = "java(cn.caijiajia.repayengine.service.util.RepayCategoryConverter.repayCategory(source.getRepayType()))")
    @Mapping(target = "extInfoMap", expression = "java(cn.caijiajia.repayengine.util.ConvertUtils.convertExtInfo(source.getExtField()))")
    @Mapping(target = "repayType", expression = "java(cn.caijiajia.repayengine.service.util.RepayCategoryConverter.repayType(source.getRepayType()))")
    RepayApplyVo toVo(TRepayApply source);

    /**
     * 批量 TRepayApply → RepayApplyVo 列表。
     *
     * @param source 还款申请 DTO 列表
     * @return 还款申请视图对象列表
     */
    List<RepayApplyVo> toVoList(List<TRepayApply> source);

}