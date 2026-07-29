package cn.caijiajia.loancore.component.processor.sync;

import cn.caijiajia.loancore.common.type.ExecuteStatus;
import cn.caijiajia.loancore.common.type.LoanEventEnum;
import cn.caijiajia.loancore.component.bo.common.LoanBO;
import cn.caijiajia.loancore.component.bo.common.TermBO;
import cn.caijiajia.loancore.component.bo.common.TermTagBo;
import cn.caijiajia.loancore.component.bo.loancode.LoanEventMappingConfig;
import cn.caijiajia.loancore.component.bo.sync.SyncTermBO;
import cn.caijiajia.loancore.component.config.ConfigsProxy;
import cn.caijiajia.loancore.component.mapper.LoanQueryMapper;
import cn.caijiajia.loancore.component.processor.sync.context.SyncTermContext;
import cn.caijiajia.loancore.component.service.query.LoanQueryService;
import cn.caijiajia.loancore.component.service.query.TermQueryService;
import cn.caijiajia.loancore.dal.dao.domain.LoanCodeConfigDO;
import cn.caijiajia.loancore.function.util.ExceptionUtils;
import cn.caijiajia.loancore.repository.LoanCodeRepositoryProxy;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.MapUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * <pre>
 * 接口入账校验
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/7/21
 */
@Component
public class SyncTermLoadCheckProcessor extends BaseSyncProcessor<SyncTermContext> {

    @Autowired
    private LoanQueryService loanQueryService;
    @Autowired
    private TermQueryService termQueryService;
    @Autowired
    protected ConfigsProxy configsProxy;
    @Autowired
    private LoanCodeRepositoryProxy loanCodeRepositoryProxy;

    @Override
    protected ExecuteStatus doProcess(SyncTermContext context) {
        SyncTermBO syncTermBO = context.getSyncTermBO();

        //加载贷款
        Map<String, LoanBO> loanMap = loanMap(syncTermBO);
        ExceptionUtils.checkArgument(MapUtils.isNotEmpty(loanMap), "贷款不存在");

        //加载分期
        Map<String, List<TermBO>> termMap = termMap(syncTermBO);
        ExceptionUtils.checkArgument(MapUtils.isNotEmpty(termMap), "贷款不存在");
        // 加载分期标签
        Map<String, List<TermTagBo>> termTagMap = termQueryService.loadTermTagMap(syncTermBO.getUid(), Lists.newArrayList(syncTermBO.getBillNo()));
        context.setLoanMap(loanMap);
        context.setTermMap(termMap);
        context.setTermTagMap(termTagMap);
        //当前分期需要深度复制
        final Map<String, List<TermBO>> currentTermMap = LoanQueryMapper.INSTANCE.snapshotTermMap(termMap);
        context.setCurrentTermMap(currentTermMap);
        //基础校验
        checkSyncTerm(syncTermBO, loanMap.get(syncTermBO.getBillNo()), termMap.get(syncTermBO.getBillNo()));
        //获取事件映射
        context.setLoanEventMappingConfigMap(loanEventMappingConfigMap());
        //账务码配置
        final Map<String, List<LoanCodeConfigDO>> loanCodeConfigMap = ObjectUtils.defaultIfNull(context.getLoanCodeConfigMap(), loanCodeRepositoryProxy.queryLoanCodeConfigMap());
        context.setLoanCodeConfigMap(loanCodeConfigMap);
        return ExecuteStatus.CONTINUE;
    }

    protected Map<LoanEventEnum, LoanEventMappingConfig> loanEventMappingConfigMap() {
        return configsProxy.getLoanEventMappingConfigMap();
    }

    protected Map<String, LoanBO> loanMap(SyncTermBO syncTermBO) {
        return loanQueryService.loadLoanMap(syncTermBO.getUid(), Lists.newArrayList(syncTermBO.getBillNo()));
    }

    protected Map<String, List<TermBO>> termMap(SyncTermBO syncTermBO) {
        return termQueryService.loadTermMap(syncTermBO.getUid(), Lists.newArrayList(syncTermBO.getBillNo()));
    }

    private void checkSyncTerm(SyncTermBO syncTermBO, LoanBO loanBO, List<TermBO> termBOS) {
        Set<Integer> unpaidTermNos = termBOS.stream().filter(it -> !it.getTermStatus().isEnd())
                .map(TermBO::getTermNo).collect(Collectors.toSet());
        ExceptionUtils.checkArgument(syncTermBO.getSyncTermItemBOS().stream()
                        .allMatch(item -> unpaidTermNos.contains(item.getTermNo())),
                "只能调整未结清的分期");
    }


}
