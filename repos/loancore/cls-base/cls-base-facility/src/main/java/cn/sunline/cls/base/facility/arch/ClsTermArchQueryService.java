package cn.sunline.cls.base.facility.arch;

import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;

import java.util.List;
import java.util.function.Function;

/**
 * <pre>
 * 归档之后的分期计划查询相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/1/18
 */
public interface ClsTermArchQueryService {

    /**
     * 支持的分期归档表
     *
     * @return
     */
    String archTable();
    /**
     * 根据借据号查询归档的分期信息
     *
     * @param billNo
     * @return
     */
    List<ClsTerm> queryArchClsTerm(String billNo);

    /**
     * 根据借据号查询归档的分期信息
     *
     * @param billNos
     * @return
     */
    List<ClsTerm> queryArchClsTerm(List<String> billNos);
    /**
     * 根据分期号查询归档的分期信息
     *
     * @param termIds
     * @return
     */
    List<ClsTerm> queryArchClsTermByTermIds(List<String> termIds);

    /**
     * 将归档分期映射成分期对象
     *
     * @param clsTermHisList
     * @param function
     * @param <T>
     * @return
     */
    default <T> List<ClsTerm> mapping(List<T> clsTermHisList, Function<T, ClsTerm> function) {
        List<ClsTerm> clsTermList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(clsTermHisList)) {
            clsTermHisList.forEach(clsTerm -> {
                clsTermList.add(function.apply(clsTerm));
            });
        }
        return clsTermList;
    }
}
