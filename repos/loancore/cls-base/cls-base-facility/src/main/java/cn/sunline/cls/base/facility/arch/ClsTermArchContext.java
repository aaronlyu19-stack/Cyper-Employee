package cn.sunline.cls.base.facility.arch;

import cn.caijiajia.framework.global.GlobalErrorResponseConstants;
import cn.sunline.cls.base.facility.arch.exception.TermArchException;
import cn.sunline.cls.base.facility.bo.TermArchGrayConfig;
import cn.sunline.cls.base.facility.config.LoanCoreAppConfig;
import cn.sunline.cls.base.facility.util.UidGrayUtil;
import cn.sunline.cls.infrastructure.shared.model.ClsLoan;
import cn.sunline.cls.infrastructure.shared.model.ClsTerm;
import cn.sunline.yer.dictionary.enums.RespCode;
import com.google.common.collect.Maps;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.compress.utils.Lists;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.InitializingBean;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * <pre>
 * 分期归档上下文对象
 * </pre>
 *
 * @author wangtaotao
 * @date 2021/2/4
 */
@Component
public class ClsTermArchContext implements InitializingBean {

    private final Map<String, ClsTermArchService> clsTermArchServiceMap = Maps.newHashMap();
    private final Map<String, ClsTermArchQueryService> clsTermArchQueryServiceMap = Maps.newHashMap();

    @Autowired
    private List<ClsTermArchService> clsTermArchServices;
    @Autowired
    private List<ClsTermArchQueryService> clsTermArchQueryServices;
    @Autowired
    private LoanCoreAppConfig appConfig;

    @Override
    public void afterPropertiesSet() throws Exception {
        for (ClsTermArchService clsTermArchService : clsTermArchServices) {
            clsTermArchServiceMap.put(clsTermArchService.archTable(), clsTermArchService);
        }
        for (ClsTermArchQueryService clsTermArchQueryService : clsTermArchQueryServices) {
            clsTermArchQueryServiceMap.put(clsTermArchQueryService.archTable(), clsTermArchQueryService);
        }
    }

    /**
     * 针对写接口,不支持已归档的还发生写操作
     *
     * @param clsLoan
     */
    public void checkLoanArch(ClsLoan clsLoan) {
        if (checkArch(clsLoan)) {
            RespCode.E_999.exception(String.format("借据已归档，不能进行处理，借据号：[%s]", clsLoan.getBillNo()));
        }
    }

    /**
     * 针对写接口,不支持已归档的还发生写操作
     *
     * @param clsLoan
     */
    public void checkLoanArch(List<ClsLoan> clsLoan) {
        if (checkArch(clsLoan)) {
            List<String> billNos = clsLoan.stream().map(ClsLoan::getBillNo).collect(Collectors.toList());
            RespCode.E_999.exception(String.format("借据已归档，不能进行处理，借据号：[%s]", billNos.toString()));
        }
    }

    /**
     * 判断订单是否已归档
     * 1:灰度总开关打开
     * 2:订单表上arch_table不为空
     *
     * @param clsLoans
     * @return
     */
    public boolean checkArch(List<ClsLoan> clsLoans) {
        return CollectionUtils.isNotEmpty(clsLoans)
                && Boolean.TRUE.equals(appConfig.getTermArchGrayConfig().getTermArchGraySwitch())
                && clsLoans.stream().anyMatch(clsLoan -> StringUtils.isNotBlank(clsLoan.getArchTable()));
    }

    /**
     * 判断订单是否已归档
     * 1:灰度总开关打开
     * 2:订单表上arch_table不为空
     *
     * @param clsLoan
     * @return
     */
    public boolean checkArch(ClsLoan clsLoan) {
        return clsLoan != null
                && Boolean.TRUE.equals(appConfig.getTermArchGrayConfig().getTermArchGraySwitch())
                && StringUtils.isNotBlank(clsLoan.getArchTable());
    }

    /**
     * 归档分期计划
     *
     * @param archTable
     * @param clsTerms
     */
    public void archTerm(String archTable, List<ClsTerm> clsTerms) {
        ClsTermArchService clsTermArchService = this.getArchService(archTable);
        clsTermArchService.archTerm(clsTerms);
    }

    /**
     * 归档分期计划回滚
     *
     * @param billNo
     */
    public void archTermRevert(String archTable, String billNo) {
        ClsTermArchService clsTermArchService = this.getArchService(archTable);
        clsTermArchService.archTermRevert(billNo);
    }

    /**
     * 根据借据号查询归档的分期信息
     *
     * @param billNo
     * @return
     */
    public List<ClsTerm> queryArchClsTerm(String archTable, String billNo) {
        ClsTermArchQueryService clsTermArchQueryService = this.getArchQueryService(archTable);
        return clsTermArchQueryService.queryArchClsTerm(billNo);
    }

    /**
     * 根据借据号查询归档的分期信息
     *
     * @param billNos
     * @return
     */
    public List<ClsTerm> queryArchClsTerm(String archTable, List<String> billNos) {
        ClsTermArchQueryService clsTermArchQueryService = this.getArchQueryService(archTable);
        return clsTermArchQueryService.queryArchClsTerm(billNos);
    }

    /**
     * 根据分期号查询归档的分期信息
     *
     * @param termIds
     * @return
     */
    public List<ClsTerm> queryArchClsTermByTermIds(List<String> termIds) {
        List<ClsTerm> clsTerms = Lists.newArrayList();
        for (ClsTermArchQueryService clsTermArchQueryService : clsTermArchQueryServices) {
            clsTerms.addAll(clsTermArchQueryService.queryArchClsTermByTermIds(termIds));
        }
        return clsTerms;
    }

    /**
     * 匹配ClsTermArchService
     *
     * @param archTable
     * @return
     */
    private ClsTermArchService getArchService(String archTable) {
        ClsTermArchService clsTermArchService = clsTermArchServiceMap.get(archTable);
        if (clsTermArchService == null) {
            throw new TermArchException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    String.format("%s archTable cant match clsTermArchService", archTable));
        }
        return clsTermArchService;
    }

    /**
     * 匹配clsTermArchQueryService
     *
     * @param archTable
     * @return
     */
    private ClsTermArchQueryService getArchQueryService(String archTable) {
        ClsTermArchQueryService clsTermArchQueryService = clsTermArchQueryServiceMap.get(archTable);
        if (clsTermArchQueryService == null) {
            throw new TermArchException(GlobalErrorResponseConstants.COMMON_CLIENT_ERROR_CODE,
                    String.format("%s archTable cant match clsTermArchService", archTable));
        }
        return clsTermArchQueryService;
    }
}
