package cn.sunline.cls.base.facility.arch;

import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;

import java.util.List;
import java.util.function.Function;

/**
 * <pre>
 * 分期归档相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/1/18
 */
public interface ClsTermArchService {

    /**
     * 支持的分期归档表
     *
     * @return
     */
    String archTable();

    /**
     * 归档分期计划
     *
     * @param clsTerms
     */
    void archTerm(List<ClsTerm> clsTerms);

    /**
     * 归档分期计划回滚
     *
     * @param billNo
     */
    void archTermRevert(String billNo);

    /**
     * 将分期映射成归档分期对象
     *
     * @param clsTerms
     * @param function
     * @param <R>
     * @return
     */
    default <R> List<R> mapping(List<ClsTerm> clsTerms, Function<ClsTerm, R> function) {
        List<R> clsTermHisList = Lists.newArrayList();
        if (CollectionUtils.isNotEmpty(clsTerms)) {
            clsTerms.forEach(clsTerm -> {
                clsTermHisList.add(function.apply(clsTerm));
            });
        }
        return clsTermHisList;
    }
}
