package cn.caijiajia.hbloandeal.service.lendv4;

import cn.caijiajia.framework.threadlocal.ParameterThreadLocal;
import cn.caijiajia.hbloandeal.common.constant.ErrorResponseConstants;
import cn.caijiajia.hbloandeal.configuration.LendUpgradeConfigs;
import cn.caijiajia.hbloandeal.domain.LendOperationRecord;
import cn.caijiajia.hbloandeal.domain.LendOperationRecordExample;
import cn.caijiajia.hbloandeal.lend.v2.common.ConfirmInfo;
import cn.caijiajia.hbloandeal.lend.v3.LendSchemeSceneEnum;
import cn.caijiajia.hbloandeal.mapper.LendOperationRecordMapper;
import cn.caijiajia.hbloandeal.service.lendv4.tryLend.TryLendV4Manage;
import cn.caijiajia.hbloandeal.util.StringUtil;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Objects;
import java.util.StringJoiner;

/**
 * 借款版本下线拦截服务
 *
 * @author gyk
 * @date 2024/05/09 10:03
 */
@Slf4j
@Service
public class DeadLineIntercept {

    @Autowired
    private LendUpgradeConfigs configs;

    @Autowired
    private TryLendV4Manage tryLendV4Manage;

    @Autowired
    private LendOperationRecordService operationRecordService;

    @Autowired
    private LendOperationRecordMapper lendOperationRecordMapper;


    private static final String HB_DS_CHANNEL = "hb_ds";

    private static final String DEAD_LINE = "deadLine";

    private static final String DEAD_DS = "deadDS";





    /**
     * 获取借款版本下线拦截-对客话术
     * 此方法用于根据用户的渠道和流程版本判断是否需要进行拦截，并返回相应的拦截信息
     *
     * @param lendStep      借款步骤
     * @param loanLifeToken 用户的借款生命周期令牌，用于标识用户的借款流程状态。
     * @param accountType   轻重资产类型
     * @param scene         借款场景枚举，标识借款的具体场景。
     * @return ConfirmInfo 拦截信息对象，如果不需要拦截则返回null。
     */
    public ConfirmInfo deadLineIntercept(String lendStep, String loanLifeToken, String accountType, LendSchemeSceneEnum scene) {
        try {
            // 检查是否为直销渠道，如果是则返回直销拦截信息
            if (hasHbDSChannel()) {
                recordLendOperation(loanLifeToken, lendStep, ErrorResponseConstants.HB_DS_INTERCEPT_DESC, ErrorResponseConstants.HB_DS_INTERCEPT_CODE);
                return buildHbDSIntercept();
            }
            // 检查是否为非借款4.0流程，如果是则返回弹框拦截信息
            if (BooleanUtils.isFalse(tryLendV4Manage.hitLendV4Gray(loanLifeToken, accountType, scene))) {
                recordLendOperation(loanLifeToken, lendStep, ErrorResponseConstants.HB_MAIN_INTERCEPT_DESC, ErrorResponseConstants.HB_MAIN_INTERCEPT_CODE);
                return buildMainIntercept();
            }
        } catch (Exception e) {
            log.warn("deadLineIntercept error", e);
        }
        return null;
    }

    /**
     * 记录借出操作的过程。
     * 该方法通过传入的借出生命周期令牌（loanLifeToken）、借出步骤（lendStep）、原因描述（reasonDesc）和原因代码（reasonCode）来记录一次借出操作的过程。
     * 对于给定的借出生命周期令牌，如果已存在记录，则更新该记录的原因描述和原因代码。
     *
     * @param loanLifeToken 借出生命周期的唯一标识符，用于查询和更新对应的借出操作记录。
     * @param lendStep      借出操作的当前步骤，可用于构建原因描述。
     * @param reasonDesc    对当前借出操作步骤的详细原因描述。
     * @param reasonCode    当前借出操作步骤的原因代码，通常用于分类或后续处理。
     */
    private void recordLendOperation(String loanLifeToken, String lendStep, String reasonDesc, int reasonCode) {
        // 根据 loanLifeToken 查询借出操作记录
        LendOperationRecord originalRecord = operationRecordService.queryRecord(loanLifeToken);
        if (Objects.nonNull(originalRecord)) {
            // 创建一个新的借出操作记录对象，用于更新原有记录
            LendOperationRecord sourceRecord = new LendOperationRecord();
            // 构建并设置原因描述
            sourceRecord.setReasonDesc(buildReasonDesc(lendStep, reasonDesc));
            // 设置原因代码
            sourceRecord.setReasonCode(String.valueOf(reasonCode));

            // 构建查询条件，用于更新操作
            LendOperationRecordExample example = new LendOperationRecordExample();
            example.createCriteria().andLoanLifeTokenEqualTo(loanLifeToken);

            // 根据查询条件更新借出操作记录
            lendOperationRecordMapper.updateByExampleSelective(sourceRecord, example);
        }
    }

    private String buildReasonDesc(String lendStep, String reasonDesc) {
        StringJoiner desc = new StringJoiner("-");
        desc.add(lendStep);
        desc.add(reasonDesc);
        return desc.toString();
    }


    /**
     * 构建并返回与直销相关的对客信息
     *
     * @return ConfirmInfo
     */
    public ConfirmInfo buildHbDSIntercept() {
        // 从配置中获取所有截止确认信息的映射
        Map<String, ConfirmInfo> deadLineConfirmInfo = configs.getDeadLineConfirmInfo();
        // 从映射中检索并返回"deadDS"的确认信息
        return deadLineConfirmInfo.get(DEAD_DS);
    }

    /**
     * 检查当前请求渠道是否为"hb_ds"。
     *
     * @return boolean - 如果当前请求渠道是"hb_ds"，返回true；否则返回false。
     */
    public boolean hasHbDSChannel() {
        return HB_DS_CHANNEL.equals(StringUtil.isNotEmptyToString(ParameterThreadLocal.getRequestChannel()));
    }


    /**
     * 借款2.0/3.0拦截弹框
     * <p>
     * 该方法不接受任何参数，从配置中弹框信息返回
     *
     * @return ConfirmInfo 包含确认弹框的响应对象
     */
    public ConfirmInfo buildMainIntercept() {
        Map<String, ConfirmInfo> deadLineConfirmInfo = configs.getDeadLineConfirmInfo();
        return deadLineConfirmInfo.get(DEAD_LINE);
    }

}
