package cn.sunline.cls.base.facility.query;

import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.cls.param.enums.TermStatus;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * 分期分组查询代理
 *
 * @author zfl
 * @date 2025/4/25 16:44
 */
@Component
public class TermGroupInquirer {

    @Autowired
    private TermInquirer termInquirer;

    /**
     * 分期分组查询
     *
     * @param billNos   分期编号
     * @param uids      用户编号
     * @param splitSize 分组大小
     * @return 分期结果
     */
    public List<ClsTerm> groupQueryClsTermsByBillNosAndUids(List<String> billNos, List<String> uids, Integer splitSize) {
        List<List<String>> batches = Lists.partition(billNos, splitSize);
        return batches.stream()
                .flatMap(batch -> {
                    List<ClsTerm> clsTerms = termInquirer.queryClsTerms(batch, uids);
                    if (CollectionUtils.isEmpty(clsTerms)) {
                        return null;
                    }
                    return clsTerms.stream();
                }).filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 分期分组查询
     *
     * @param termIds   分期编号
     * @param splitSize 分组大小
     * @return 分期结果
     */
    public List<ClsTerm> groupQueryClsTermsByTermIds(List<String> termIds, int splitSize) {
        List<List<String>> batches = Lists.partition(termIds, splitSize);
        return batches.stream()
                .flatMap(batch -> {
                    List<ClsTerm> clsTerms = termInquirer.queryClsTermByTermIds(batch);
                    if (CollectionUtils.isEmpty(clsTerms)) {
                        return null;
                    }
                    return clsTerms.stream();
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }


    /**
     * 分期分组查询
     *
     * @param uid        用户编号
     * @param billNos    分期编号
     * @param termStatus 分期状态
     * @param splitSize  分组大小
     * @return 分期结果
     */
    public List<ClsTerm> groupQueryClsTermsByUidAndBillNosAndTermStatus(String uid, List<String> billNos, List<TermStatus> termStatus, int splitSize) {
        List<List<String>> batches = Lists.partition(billNos, splitSize);
        return batches.stream()
                .flatMap(batch -> {
                    List<ClsTerm> clsTerms = termInquirer.queryClsTermsByUidAndBillNosAndTermStatus(uid, batch, termStatus);
                    if (CollectionUtils.isEmpty(clsTerms)) {
                        return null;
                    }
                    return clsTerms.stream();
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 分期分组查询
     *
     * @param billNos   分期编号
     * @param splitSize 分组大小
     * @return 分期结果
     */
    public List<ClsTerm> groupQueryClsTermsByBillNos(List<String> billNos, int splitSize) {
        List<List<String>> batches = Lists.partition(billNos, splitSize);
        return batches.stream()
                .flatMap(batch -> {
                    List<ClsTerm> clsTerms = termInquirer.queryClsTermsByBillNos(batch);
                    if (CollectionUtils.isEmpty(clsTerms)) {
                        return null;
                    }
                    return clsTerms.stream();
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

    /**
     * 分组查询分期计划
     *
     * @param termStatus 状态
     * @param billNos    借据号
     * @param splitSize  分组大小
     * @return 分期计划
     */
    public List<ClsTerm> groupQueryClsTermsByBillNosAndTermStatus(List<String> billNos, List<TermStatus> termStatus, int splitSize) {
        List<List<String>> batches = Lists.partition(billNos, splitSize);
        return batches.stream()
                .flatMap(batch -> {
                    List<ClsTerm> clsTerms = termInquirer.queryClsTermsByBillNosAndTermStatus(batch, termStatus);
                    if (CollectionUtils.isEmpty(clsTerms)) {
                        return null;
                    }
                    return clsTerms.stream();
                })
                .filter(Objects::nonNull)
                .collect(Collectors.toList());
    }

}
