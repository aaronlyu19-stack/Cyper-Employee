package cn.caijiajia.lendengine.service.impl.lightasset;

import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.req.LightAssetOrderReq;
import cn.caijiajia.lendengine.common.resp.LightAssetOrderResp;
import cn.caijiajia.lendengine.domain.TLendApply;
import cn.caijiajia.lendengine.domain.TLendApplyExample;
import cn.caijiajia.lendengine.mapper.TLendApplyMapper;
import cn.caijiajia.lendengine.service.impl.lendapply.TidbLendApplyService;
import cn.caijiajia.lendengine.service.impl.lightasset.utils.LightAssetProxyService;
import cn.caijiajia.lendengine.service.lendapply.LendApplyStatus;
import cn.caijiajia.lendengine.service.lendapply.utils.LendApplyStatusUtils;
import cn.caijiajia.lendengine.service.lightasset.ILightAssetService;
import cn.caijiajia.lendengine.service.lightasset.LightAssetOrderCountInput;
import cn.caijiajia.lendengine.util.Args;
import cn.caijiajia.lendengine.util.LightUtils;
import cn.caijiajia.loanutil.enums.BankEnum;
import cn.caijiajia.loanutil.enums.BusinessTypeEnum;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.assertj.core.util.Lists;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.*;
import java.util.stream.Collectors;

import static java.util.stream.Collectors.collectingAndThen;
import static java.util.stream.Collectors.toCollection;

/**
 * Name: cn.caijiajia.lendengine.service.impl.lightasset<br>
 * Date: 2020-04-26<br>
 * Time: 11:55<br>
 *
 * @author zhangzhiwei
 */
@Service
public class LightAssetServiceImpl implements ILightAssetService {

    @Resource
    private TLendApplyMapper lendApplyMapper;

    @Resource(name = "jdbcTemplate")
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private LightAssetProxyService lightAssetProxyService;

    @Autowired
    private TidbLendApplyService tidbLendApplyService;


    /**
     * 入参包含payoff，不含lent场景
     *
     * @param req
     * @return
     */
    public static boolean containsPayOffAndNotContainsLent(LightAssetOrderReq req) {
        return CollectionUtils.isNotEmpty(req.getLendStatues()) && req.getLendStatues().contains(LendApplyStatus.payoff.name()) && !req.getLendStatues().contains(LendApplyStatus.lent.name());
    }

    /**
     * 入参包含lent，不含payoff场景
     *
     * @param req
     * @return
     */
    public static boolean containsLentAndNotContainsPayOff(LightAssetOrderReq req) {
        return CollectionUtils.isNotEmpty(req.getLendStatues()) && req.getLendStatues().contains(LendApplyStatus.lent.name()) && !req.getLendStatues().contains(LendApplyStatus.payoff.name());
    }

    /**
     * 查询轻资产订单信息
     *
     * @param lightAssetOrderReq 查询参数
     * @return 订单信息
     */
    @Override
    public List<LightAssetOrderResp> queryLightAssetOrderInfo(LightAssetOrderReq lightAssetOrderReq) {
        validReq(lightAssetOrderReq);
        //查询订单信息
        List<TLendApply> tLendApplies = this.queryBuildLendApply(lightAssetOrderReq);
        if (CollectionUtils.isNotEmpty(tLendApplies)) {
            lightAssetProxyService.handleForLentStatus(tLendApplies);

            // 订单结清查询资方
            for (TLendApply lendApply : tLendApplies) {
                if (!LendApplyStatus.isLent(lendApply.getApplyStatus())) {
                    continue;
                }
                lightAssetProxyService.lightOrderStatusSync(lendApply);
            }
            /**
             * 需去除lent订单
             */
            if (containsPayOffAndNotContainsLent(lightAssetOrderReq)) {
                tLendApplies = tLendApplies.stream().filter(apply -> !LendApplyStatus.isLent(apply.getApplyStatus())).collect(Collectors.toList());
            }
            /**
             * 迁移后，需去除payoff订单
             */
            if (containsLentAndNotContainsPayOff(lightAssetOrderReq)) {
                tLendApplies = tLendApplies.stream().filter(apply -> !LendApplyStatus.isPayOff(apply.getApplyStatus())).collect(Collectors.toList());
            }
            List<LightAssetOrderResp> lightAssetOrderResps = Lists.newArrayList();
            for (TLendApply lendApply : tLendApplies) {
                //去除极限贷订单
                if (lendApply.getOrderNo().startsWith("JX")) {
                    continue;
                }
                lightAssetOrderResps.add(convertToResp(lendApply));
            }
            return lightAssetOrderResps;
        }
        return null;
    }

    /**
     * 查询轻资产借款记录
     *
     * @param lightAssetOrderReq 请求参数
     * @return 订单信息
     */
    private List<TLendApply> queryBuildLendApply(LightAssetOrderReq lightAssetOrderReq) {
        //查询tidb||mysql数据
        return checkAccountTypes(lightAssetOrderReq) ? Lists.newArrayList()
                : tidbLendApplyService.queryLendApply(buildQueryExample(lightAssetOrderReq), lightAssetOrderReq.isColdBackupQuery());
    }

    @Override
    public long queryLightAssetOrderCount(String uid) {
        return lendApplyMapper.countLightAssetOrderByUid(uid);
    }

    private TLendApplyExample buildQueryExample(LightAssetOrderReq lightAssetOrderReq) {

        TLendApplyExample example = new TLendApplyExample();
        TLendApplyExample.Criteria criteria = example.createCriteria();
        if (StringUtils.isNotEmpty(lightAssetOrderReq.getUid())) {
            criteria.andUidEqualTo(lightAssetOrderReq.getUid());
        }
        if (StringUtils.isNotEmpty(lightAssetOrderReq.getBizSerial())) {
            criteria.andBizSerialEqualTo(lightAssetOrderReq.getBizSerial());
        }
        if (CollectionUtils.isNotEmpty(lightAssetOrderReq.getOrderNos())) {
            criteria.andOrderNoIn(lightAssetOrderReq.getOrderNos());
        }
        if (CollectionUtils.isNotEmpty(lightAssetOrderReq.getCusOrderNos())) {
            criteria.andCusOrderNoIn(lightAssetOrderReq.getCusOrderNos());
        }

        andApplyStatusIn(lightAssetOrderReq, criteria);

        if (CollectionUtils.isNotEmpty(lightAssetOrderReq.getAssetBanks())) {
            criteria.andAssetBankIn(lightAssetOrderReq.getAssetBanks());
        }
        if (CollectionUtils.isNotEmpty(lightAssetOrderReq.getAssetProductIds())) {
            criteria.andAssetProductIdIn(lightAssetOrderReq.getAssetProductIds());
        }
        //防止入参只传了BALANCE_TRANSFER，没传boc
        if (CollectionUtils.isNotEmpty(lightAssetOrderReq.getAccountTypes())) {
            criteria.andAccountTypeIn(getAccountTypes(lightAssetOrderReq));
        } else {
            criteria.andAccountTypeIn(Lists.newArrayList(LightUtils.accountTypes));
        }
        return example;
    }

    /**
     * 订单状态处理
     *
     * @param lightAssetOrderReq 请求参数
     * @param criteria 查询条件
     */
    private void andApplyStatusIn(LightAssetOrderReq lightAssetOrderReq, TLendApplyExample.Criteria criteria) {
        List<String> status = LendApplyStatusUtils.convertStatus(lightAssetOrderReq.getLendStatues());
        if (containsPayOffAndNotContainsLent(lightAssetOrderReq)) {
            status.add(LendApplyStatus.lent.name());
        }
        criteria.andApplyStatusIn(status);
    }

    private Boolean checkAccountTypes(LightAssetOrderReq lightAssetOrderReq) {
        return CollectionUtils.isNotEmpty(lightAssetOrderReq.getAccountTypes()) && CollectionUtils.isEmpty(getAccountTypes(lightAssetOrderReq));
    }

    private List<String> getAccountTypes(LightAssetOrderReq lightAssetOrderReq) {
        List<String> accountTypes = lightAssetOrderReq.getAccountTypes();
        List<String> accountTypesTemp = Lists.newArrayList(LightUtils.accountTypes);
        accountTypes = accountTypes.stream().filter(accountTypesTemp::contains)
                .collect(Collectors.toList());
        return accountTypes;
    }

    /**
     * 轻资产订单查询接口兼容BOC订单账户类型为BT的场景
     */
    private TLendApplyExample getBtLightOrdersQueryExample(LightAssetOrderReq lightAssetOrderReq) {

        TLendApplyExample example = new TLendApplyExample();
        TLendApplyExample.Criteria criteria = example.createCriteria();
        Boolean hasBt = CollectionUtils.isNotEmpty(lightAssetOrderReq.getAccountTypes()) && !lightAssetOrderReq.getAccountTypes().contains("BALANCE_TRANSFER");
        Boolean hasBoc = CollectionUtils.isNotEmpty(lightAssetOrderReq.getAssetBanks()) && !lightAssetOrderReq.getAssetBanks().contains(BankEnum.BOC.name());
        if (hasBt || hasBoc) {
            return null;
        }
        if (StringUtils.isNotEmpty(lightAssetOrderReq.getUid())) {
            criteria.andUidEqualTo(lightAssetOrderReq.getUid());
        }
        if (StringUtils.isNotEmpty(lightAssetOrderReq.getBizSerial())) {
            criteria.andBizSerialEqualTo(lightAssetOrderReq.getBizSerial());
        }
        if (CollectionUtils.isNotEmpty(lightAssetOrderReq.getOrderNos())) {
            criteria.andOrderNoIn(lightAssetOrderReq.getOrderNos());
        }
        if (CollectionUtils.isNotEmpty(lightAssetOrderReq.getCusOrderNos())) {
            criteria.andCusOrderNoIn(lightAssetOrderReq.getCusOrderNos());
        }
        andApplyStatusIn(lightAssetOrderReq, criteria);

        criteria.andAssetBankEqualTo(BankEnum.BOC.name())
                .andAccountTypeIn(Lists.newArrayList("BALANCE_TRANSFER"));

        return example;
    }

    /**
     * 轻资产订单转换
     *
     * @param lendApply 借款申请单
     * @return 轻资产订单结果
     */
    private LightAssetOrderResp convertToResp(TLendApply lendApply) {
        return LightAssetOrderResp.builder()
                .uid(lendApply.getUid())
                .orderNo(lendApply.getOrderNo())
                .bizSerial(lendApply.getBizSerial())
                .lendStatus(LendApplyStatusUtils.convertToLoanStatus(lendApply.getApplyStatus()))
                .applyStatus(lendApply.getApplyStatus())
                .accountType(lendApply.getAccountType())
                .bizType(lendApply.getBizType())
                .stage(lendApply.getStage().intValue())
                .lendAmount(lendApply.getLendAmount())
                .assetBank(lendApply.getAssetBank())
                .assetProductId(lendApply.getAssetProductId())
                .lendCardId(lendApply.getLendCardId())
                .lendSource(lendApply.getSource())
                .createdAt(lendApply.getCreatedAt())
                .cusOrderNo(lendApply.getCusOrderNo())
                .build();
    }

    /**
     * 参数校验
     *
     * @param lightAssetOrderReq
     */
    private void validReq(LightAssetOrderReq lightAssetOrderReq) {
        if (StringUtils.isEmpty(lightAssetOrderReq.getUid()) && CollectionUtils.isEmpty(lightAssetOrderReq.getOrderNos())
                && StringUtils.isEmpty(lightAssetOrderReq.getBizSerial()) && CollectionUtils.isEmpty(lightAssetOrderReq.getCusOrderNos())) {
            throw new CjjClientException(ErrorRspCode.LIGHT_ASSET_VALID_REQ_ERROR.getCode(), ErrorRspCode.LIGHT_ASSET_VALID_REQ_ERROR.getMsg());
        }

    }


    /**
     * 参数逻辑转换同{@link #queryLightAssetOrderInfo}
     *
     * @param input
     * @return
     */
    @Override
    public long queryLightAssetOrderCountV2(LightAssetOrderCountInput input) {
        Args.notEmpty(input.getUid(), "uid");
        List<String> subSql = Lists.newArrayList(getLightSql(input), getBtLightSql(input));
        subSql.removeAll(Collections.singleton(null));
        if (CollectionUtils.isEmpty(subSql)) {
            return 0;
        }
        StringBuilder sql = new StringBuilder();
        sql.append("select count(*) from t_lend_apply where uid = ")
                .append(addSingleDog(input.getUid()))
                //去除极限贷订单
                .append(" and order_no not like 'JX%' ")
                .append(addCriterion("apply_status", LendApplyStatusUtils.convertStatus(input.getApplyStatus())))
                .append(" and ( ").append(StringUtils.join(subSql, " or ")).append(" ) ");
        return jdbcTemplate.queryForObject(sql.toString(), Long.class);
    }

    private String getLightSql(LightAssetOrderCountInput input) {
        List<String> accountTypes = Lists.newArrayList(LightUtils.accountTypes);
        List<String> lightAccountTypes = Lists.newArrayList(input.getAccountTypes());
        if (CollectionUtils.isNotEmpty(lightAccountTypes)) {
            lightAccountTypes = lightAccountTypes.stream().filter(accountTypes::contains).collect(Collectors.toList());
        } else {
            lightAccountTypes = accountTypes;
        }
        if (CollectionUtils.isEmpty(lightAccountTypes)) {
            return null;
        }
        StringBuilder sql = new StringBuilder();
        sql.append("(")
                .append(addCriterion("asset_bank", input.getAssetBanks()))
                .append(addCriterion("account_type", lightAccountTypes));
        return getSubSql(sql);
    }

    private String getBtLightSql(LightAssetOrderCountInput input) {
        if (CollectionUtils.isNotEmpty(input.getAssetBanks()) && !input.getAssetBanks().contains(BankEnum.BOC.name())) {
            return null;
        }
        if (CollectionUtils.isNotEmpty(input.getAccountTypes()) && !input.getAccountTypes().contains(BusinessTypeEnum.BALANCE_TRANSFER.name())) {
            return null;
        }
        StringBuilder sql = new StringBuilder();
        sql.append("(")
                .append(addCriterion("asset_bank", BankEnum.BOC.name()))
                .append(addCriterion("account_type", BusinessTypeEnum.BALANCE_TRANSFER.name()));
        return getSubSql(sql);
    }

    private String getSubSql(StringBuilder sql) {
        return sql.append(")").toString().replace("( and", "(");
    }


    private String addCriterion(String key, Object val) {
        if (Objects.isNull(val)) {
            return StringUtils.EMPTY;
        }
        StringBuilder sql = new StringBuilder();
        sql.append(" and ").append(key);
        if (val instanceof Collection) {
            sql.append(" in ( ")
                    .append(((Collection) val).stream().filter(Objects::nonNull).map(this::addSingleDog).collect(Collectors.joining(",")))
                    .append(" ) ");
        } else {
            sql.append(" = ").append(addSingleDog(val));
        }
        return sql.toString();
    }

    private String addSingleDog(Object val) {
        return StringUtils.join(" '", val, "' ");
    }
}
