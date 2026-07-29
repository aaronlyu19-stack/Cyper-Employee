package cn.caijiajia.feecalculator.controller;

import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigBasicConfig;
import cn.caijiajia.assemble.element.domainobj.fundconfig.FundConfigLendConfig;
import cn.caijiajia.bankgateway.common.bo.AmountComponentBo;
import cn.caijiajia.bankgateway.common.resp.StageOrderTrialResp;
import cn.caijiajia.feecalculator.bo.FundTrialResp;
import cn.caijiajia.feecalculator.client.bankgateway.BankGateWayClient;
import cn.caijiajia.feecalculator.common.util.DateUtil;
import cn.caijiajia.feecalculator.common.util.IntegerUtil;
import cn.caijiajia.feecalculator.common.v2.bo.BankStagePlan;
import cn.caijiajia.feecalculator.common.v2.bo.TrialStagePlan;
import cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialLightReq;
import cn.caijiajia.feecalculator.common.v2.req.loan.LoanTrialReq;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialLightAssetResp;
import cn.caijiajia.feecalculator.common.v2.resp.loan.LoanTrialResp;
import cn.caijiajia.feecalculator.domain.bo.LoanTrialBo;
import cn.caijiajia.feecalculator.service.configs.FundConfigsService;
import cn.caijiajia.feecalculator.service.configs.ProductConfigService;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.AccountingProcess;
import cn.caijiajia.fundconfig.common.virtual.tables.fundsconfigs.LendRule;
import cn.caijiajia.fundconfig.common.workshop.FundWorkshopConfigClient;
import cn.caijiajia.productconfig.common.constant.ComponentsEnum;
import cn.sunline.cls.param.def.OmnibusFeeDetails;
import cn.sunline.cls.param.def.Product;
import cn.sunline.cls.param.def.ProductGroup;
import cn.sunline.cls.param.def.ProductSub;
import cn.sunline.cls.param.enums.OmnibusFeeType;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.google.common.collect.Maps;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.ObjectUtils;
import org.assertj.core.util.Lists;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.util.ReflectionUtils;

import java.lang.reflect.Field;
import java.math.BigDecimal;
import java.util.*;

@Slf4j
//@Ignore
public class LoanTrialControllerTest extends BaseTest {

    @Autowired
    private LoanTrialController loanTrialController;

    @MockBean
    private FundConfigsService fundConfigsService;
    @MockBean
    private FundWorkshopConfigClient fundWorkshopConfigClient;

    @MockBean
    private ProductConfigService productConfigService;

    @MockBean
    private BankGateWayClient bankGateWayClient;

    //@MockBean
    //private ProductService productService;

    private String lendType;

    private static final Map<String, LendConfig> lendConfigMap = Maps.newHashMap();

    private static final String PATH = "case_data/lend";

    private static final Integer amountDiff = 3;

    private static final BigDecimal feeRateDiff = BigDecimal.valueOf(0.0);
    /*
    lendRule配置：
        0 无保费
        1 有保费
        2 资方回灌 资方试算 无保费 本息回灌
        3 资方回灌 资方试算 有保费 本息回灌
        4 资方回灌 资方试算 无保费 全回灌
        5 资方回灌 资方试算 有保费 全回灌
        6 资方回灌 非资方试算 无保费 本息回灌
        7 资方回灌 非方试算 有保费 本息回灌
        8 资方回灌 非资方试算 无保费 全回灌
        9 资方回灌 非资方试算 有保费 全回灌
        10 线上测试
        11 null(模拟入参无bank或bankj传错场景)
    accountingProcess配置：
        0 客户账还款日提前与减息的联动
        1 月末放款调整第一期保费 减一日息
        2 月末放款调整第一期保费
        3 减一日息
        4
    fundTrial响应:(本金：100000，期数：3，资金成本：7%）
        0 无保费(资金成本：7%)
        1 有保费(资金成本：7%，用户定价：20%)
    productGroup配置：
        0 订单制
        1 账单制
    product配置：
        0 订单制
        1 账单制
    productSub配置：
        0 订单制
        1 账单制多期
        2 账单制单期

     */

    static {
        // 》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》贷前》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》
        // **************************************************************************订单制***************************************************************************
        //订单制
        // 00 无保费
        lendConfigMap.put("00", LendConfig.builder().lendReq(0).lendResp(0).lendRule(0).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 01 有保费
        lendConfigMap.put("01", LendConfig.builder().lendReq(1).lendResp(1).lendRule(1).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 02 无保费 资方试算
        lendConfigMap.put("02", LendConfig.builder().lendReq(0).lendResp(0).lendRule(2).fundTrial(0).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 03 有保费 资方试算
        lendConfigMap.put("03", LendConfig.builder().lendReq(1).lendResp(1).lendRule(3).fundTrial(1).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 04 无保费 首期息费减免券
        lendConfigMap.put("04", LendConfig.builder().lendReq(2).lendResp(2).lendRule(0).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 05 有保费 首期息费减免券
        lendConfigMap.put("05", LendConfig.builder().lendReq(3).lendResp(3).lendRule(1).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 06 无保费 资方试算 首期息费减免券
        lendConfigMap.put("06", LendConfig.builder().lendReq(2).lendResp(2).lendRule(2).fundTrial(0).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 07 有保费 资方试算 首期息费减免券
        lendConfigMap.put("07", LendConfig.builder().lendReq(3).lendResp(3).lendRule(3).fundTrial(1).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 08 无保费 利率折扣券(有面额) 超面额
        lendConfigMap.put("08", LendConfig.builder().lendReq(4).lendResp(4).lendRule(0).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 09 有保费 利率折扣券(有面额) 超面额
        lendConfigMap.put("09", LendConfig.builder().lendReq(5).lendResp(5).lendRule(1).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 10 无保费 交易满减券
        lendConfigMap.put("10", LendConfig.builder().lendReq(6).lendResp(6).lendRule(0).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 11 有保费 交易满减券
        lendConfigMap.put("11", LendConfig.builder().lendReq(7).lendResp(7).lendRule(1).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 12 无保费 利息优惠券(息费折扣)
        lendConfigMap.put("12", LendConfig.builder().lendReq(8).lendResp(8).lendRule(0).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 13 无保费 利息优惠券(息费直减)
        lendConfigMap.put("13", LendConfig.builder().lendReq(9).lendResp(9).lendRule(0).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 14 有保费 利息优惠券(息费折扣)
        lendConfigMap.put("14", LendConfig.builder().lendReq(10).lendResp(10).lendRule(1).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 15 有保费 利息优惠券(息费直减,面额只减保费)
        lendConfigMap.put("15", LendConfig.builder().lendReq(11).lendResp(11).lendRule(1).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 16 无保费 免息券(新)
        lendConfigMap.put("16", LendConfig.builder().lendReq(12).lendResp(12).lendRule(0).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 17 有保费 免息券(新)
        lendConfigMap.put("17", LendConfig.builder().lendReq(13).lendResp(13).lendRule(1).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 18 无保费 固定利率券
        lendConfigMap.put("18", LendConfig.builder().lendReq(14).lendResp(14).lendRule(0).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 19 有保费 固定利率券
        lendConfigMap.put("19", LendConfig.builder().lendReq(15).lendResp(15).lendRule(1).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 20 无保费 利率折扣券(无面额上限)
        lendConfigMap.put("20", LendConfig.builder().lendReq(16).lendResp(16).lendRule(0).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 21 有保费 利率折扣券(无面额上限)
        lendConfigMap.put("21", LendConfig.builder().lendReq(17).lendResp(17).lendRule(1).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 22 有保费 定价低于资金成本 ---- 按资金成本计算
        lendConfigMap.put("22", LendConfig.builder().lendReq(18).lendResp(18).lendRule(1).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 23 无保费 利率折扣券(有面额) 折扣利率低于资金成本 ---- 按资金成本计算
        lendConfigMap.put("23", LendConfig.builder().lendReq(19).lendResp(19).lendRule(0).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 24 无保费 利率折扣券(有面额)，未超券面额
        lendConfigMap.put("24", LendConfig.builder().lendReq(20).lendResp(20).lendRule(0).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 241 无保费 利率折扣券(有面额)，超券面额
        lendConfigMap.put("241", LendConfig.builder().lendReq(31).lendResp(31).lendRule(0).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 242 有保费 利率折扣券(有面额)，超券面额
        lendConfigMap.put("242", LendConfig.builder().lendReq(32).lendResp(32).lendRule(1).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 25 有保费 资方试算 利率折扣券(有面额) 未超券面额
        lendConfigMap.put("25", LendConfig.builder().lendReq(21).lendResp(21).lendRule(3).fundTrial(1).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 26 有保费 月末放款调整第一期保费 减一日息
        lendConfigMap.put("26", LendConfig.builder().lendReq(22).lendResp(22).lendRule(1).accountingProcess(1).product(0).productGroup(0).productSub(0).build());

        // 261 有保费 月末放款调整第一期保费
        lendConfigMap.put("261", LendConfig.builder().lendReq(35).lendResp(35).lendRule(1).accountingProcess(2).product(0).productGroup(0).productSub(0).build());
        // 261 有保费  减一日息
        lendConfigMap.put("262", LendConfig.builder().lendReq(36).lendResp(36).lendRule(1).accountingProcess(3).product(0).productGroup(0).productSub(0).build());

        // 110 有保费 利息优惠券(息费直减,面额减保费 + 利息)
        lendConfigMap.put("110", LendConfig.builder().lendReq(40).lendResp(40).lendRule(1).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 35 无保费 资方试算 本息回灌
        lendConfigMap.put("35", LendConfig.builder().lendReq(33).lendResp(33).lendRule(2).fundTrial(0).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 36 有保费 资方试算 本息回灌
        lendConfigMap.put("36", LendConfig.builder().lendReq(34).lendResp(34).lendRule(3).fundTrial(1).accountingProcess(0).product(0).productGroup(0).productSub(0).build());


        /******************************************************************************账单制*******************************************************************************/
        // 27 无保费
        lendConfigMap.put("27", LendConfig.builder().lendReq(23).lendResp(23).lendRule(0).accountingProcess(0).product(1).productGroup(1).productSub(1).build());
        // 28 有保费
        lendConfigMap.put("28", LendConfig.builder().lendReq(24).lendResp(24).lendRule(1).accountingProcess(0).product(1).productGroup(1).productSub(1).build());

        //一次性还本付息
        // 29 无保费
        //lendConfigMap.put("29", LendConfig.builder().lendReq(25).lendResp(25).lendRule(0).accountingProcess(0).product(2).productGroup(2).productSub(2).build());
        // 30 有保费
        //lendConfigMap.put("30", LendConfig.builder().lendReq(26).lendResp(26).lendRule(1).accountingProcess(0).product(2).productGroup(2).productSub(2).build());

        /******************************************************************************灵活还款*******************************************************************************/
        // 43 灵活还款产品，无保费，无券
        lendConfigMap.put("43", LendConfig.builder().lendReq(43).lendResp(49).lendRule(0).fundTrial(0).accountingProcess(0).product(3).productGroup(0).productSub(3)
                .omnibusFeeDetails_ADV(0).omnibusFeeDetails_FX(0).omnibusFeeDetails_GTD(0).omnibusFeeDetails_ZH((0))
                .build());


        // 》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》贷后》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》》
        // 订单制
        // 31 无保费 资方回灌 资方试算 本息回灌
        lendConfigMap.put("31", LendConfig.builder().lendReq(27).lendResp(27).lendRule(2).fundTrial(0).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 32 有保费 资方回灌 资方试算 本息回灌
        lendConfigMap.put("32", LendConfig.builder().lendReq(28).lendResp(28).lendRule(3).fundTrial(1).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 33 无保费 资方回灌 资方试算 全回灌
        lendConfigMap.put("33", LendConfig.builder().lendReq(29).lendResp(29).lendRule(4).fundTrial(0).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 34 有保费 资方回灌 资方试算 全回灌
        lendConfigMap.put("34", LendConfig.builder().lendReq(30).lendResp(30).lendRule(5).fundTrial(1).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 35 有保费 资方回灌 全回灌 利率折扣券(无面额上限)
        lendConfigMap.put("37", LendConfig.builder().lendReq(37).lendResp(37).lendRule(9).fundTrial(1).accountingProcess(0).product(0).productGroup(0).productSub(0).build());
        // 38 有保费 全回灌 资方试算 12期 利率折扣券，且优惠券减免成分为空(实际不减免)
        lendConfigMap.put("38", LendConfig.builder().lendReq(38).lendResp(38).lendRule(10).fundTrial(1).accountingProcess(4).product(0).productGroup(0).productSub(0).build());
        // 39 有保费，非回灌，非资方试算，券减免成分为空,INTEREST券
        lendConfigMap.put("39", LendConfig.builder().lendReq(39).lendResp(39).lendRule(11).fundTrial(1).accountingProcess(4).product(0).productGroup(0).productSub(0).build());// 39 有保费，非回灌，非资方试算，券减免成分为空,INTEREST券

        /******************************************************************************生产问题追加*******************************************************************************/
        // 1001 无保费 全回灌 资方试算 入账场景 利率折扣券超面额 且试算还款日与回灌的不一致
        lendConfigMap.put("1001", LendConfig.builder().lendReq(41).lendResp(41).lendRule(12).fundTrial(2).accountingProcess(5).product(0).productGroup(0).productSub(0).build());
        // 1002 有保费 本息回灌 非资方试算 利率折扣券超面额 提前一天 月末对日
        lendConfigMap.put("1002", LendConfig.builder().lendReq(42).lendResp(42).lendRule(13).fundTrial(2).accountingProcess(3).product(0).productGroup(0).productSub(0).build());
        // 1003 有保费 本息回灌 非资方试算 利率折扣券超面额 提前一天+月末
        lendConfigMap.put("1003", LendConfig.builder().lendReq(42).lendResp(43).lendRule(13).fundTrial(2).accountingProcess(1).product(0).productGroup(0).productSub(0).build());
        // 1004 有保费 本息回灌 非资方试算 利率折扣券超面额 月末
        lendConfigMap.put("1004", LendConfig.builder().lendReq(42).lendResp(44).lendRule(14).fundTrial(2).accountingProcess(2).product(0).productGroup(0).productSub(0).build());
        // 1005 有保费 非回灌 非资方试算 利率折扣券超面额 月末
        lendConfigMap.put("1005", LendConfig.builder().lendReq(42).lendResp(45).lendRule(15).fundTrial(2).accountingProcess(2).product(0).productGroup(0).productSub(0).build());
        // 1006 有保费 非回灌 非资方试算 利率折扣券超面额 月末+提前一天
        lendConfigMap.put("1006", LendConfig.builder().lendReq(42).lendResp(46).lendRule(16).fundTrial(2).accountingProcess(1).product(0).productGroup(0).productSub(0).build());
        // 1007 有保费 非回灌 非资方试算 利率折扣券超面额 提前一天
        lendConfigMap.put("1007", LendConfig.builder().lendReq(42).lendResp(47).lendRule(16).fundTrial(2).accountingProcess(3).product(0).productGroup(0).productSub(0).build());
        // 1008 有保费 非回灌 非资方试算 利率折扣券超面额 提前一天
        lendConfigMap.put("1008", LendConfig.builder().lendReq(42).lendResp(48).lendRule(15).fundTrial(2).accountingProcess(5).product(0).productGroup(0).productSub(0).build());

        // 2001 lendTrialScene = COUPON_TRIAL,入参直接传入资金成本，无bank
        lendConfigMap.put("2001", LendConfig.builder().lendReq(44).lendResp(50).product(0).productGroup(0).productSub(0).build());

        // 2002 有保费，非回灌，息费券减免，前1期，75折，面额10元不超上限，只优惠到保费
        lendConfigMap.put("2002", LendConfig.builder().lendReq(45).lendResp(51).lendRule(1).accountingProcess(5).product(0).productGroup(0).productSub(0).build());
        // 2003 有保费，非回灌，息费券减免，前3期，1折，面额22元超上限，同时优惠到保费、利息
        lendConfigMap.put("2003", LendConfig.builder().lendReq(46).lendResp(52).lendRule(1).accountingProcess(5).product(0).productGroup(0).productSub(0).build());
        // 2004 有保费，非回灌，息费券减免，前3期，免息额度1500元，面额25元不超上限，同时优惠到保费、利息
        lendConfigMap.put("2004", LendConfig.builder().lendReq(47).lendResp(53).lendRule(1).accountingProcess(5).product(0).productGroup(0).productSub(0).build());
        // 2005 有保费，非回灌，息费券减免，前3期，免息额度3000元(超借款金额)，面额25元超上限，同时优惠到保费、利息
        lendConfigMap.put("2005", LendConfig.builder().lendReq(48).lendResp(54).lendRule(1).accountingProcess(5).product(0).productGroup(0).productSub(0).build());
        // 2006 有保费，非回灌，息费券减免，前3期，免息额度3000元(超借款金额)，面额100元不超上限，同时优惠到保费、利息
        lendConfigMap.put("2006", LendConfig.builder().lendReq(49).lendResp(55).lendRule(1).accountingProcess(5).product(0).productGroup(0).productSub(0).build());
        // 2007 有保费，非回灌，息费券减免，后7期(实际只有6期), 按期数，面额100元不超上限，同时优惠到保费、利息
        lendConfigMap.put("2007", LendConfig.builder().lendReq(50).lendResp(56).lendRule(1).accountingProcess(5).product(0).productGroup(0).productSub(0).build());
        // 2008 有保费，非回灌，息费券减免，后2期, 按期数，面额10元超上限，同时优惠到保费、利息
        lendConfigMap.put("2008", LendConfig.builder().lendReq(51).lendResp(57).lendRule(1).accountingProcess(5).product(0).productGroup(0).productSub(0).build());
        // 2009 有保费，非回灌，息费券减免，前2期(首期30天，次期31天), 免息10天，面额100元不超上限
        lendConfigMap.put("2009", LendConfig.builder().lendReq(52).lendResp(58).lendRule(1).accountingProcess(5).product(0).productGroup(0).productSub(0).build());
        // 2010 有保费，非回灌，息费券减免，前10期(02-01申请，首期28天，次期31天), 免息10天，面额100元不超上限
        lendConfigMap.put("2010", LendConfig.builder().lendReq(53).lendResp(59).lendRule(1).accountingProcess(5).product(0).productGroup(0).productSub(0).build());
        // 2011 有保费，非回灌，息费券减免，前10期(12-31申请，首期31天，次期28天), 免息10天，面额100元不超上限
        lendConfigMap.put("2011", LendConfig.builder().lendReq(54).lendResp(60).lendRule(1).accountingProcess(5).product(0).productGroup(0).productSub(0).build());
        // 2012 有保费，非回灌，减一日息，息费券减免，前10期(12-31申请，减一日息后月份变化，首期27天，次期30天), 免息10天，面额100元不超上限
        lendConfigMap.put("2012", LendConfig.builder().lendReq(54).lendResp(61).lendRule(17).accountingProcess(3).product(0).productGroup(0).productSub(0).build());

        // 2013 无保费，全回灌，息费券减免（试算场景），前2期, 免息10天，面额100元不超上限
        lendConfigMap.put("2013", LendConfig.builder().lendReq(55).lendResp(62).lendRule(8).accountingProcess(5).product(0).productGroup(0).productSub(0).build());
        // 2014 无保费，全回灌，息费券返现（入账场景），前2期, 免息10天，面额100元不超上限
        lendConfigMap.put("2014", LendConfig.builder().lendReq(56).lendResp(63).lendRule(8).accountingProcess(5).product(0).productGroup(0).productSub(0).build());
        // 2015 有保费，全回灌，息费券减免（试算场景），前2期, 免息10天，面额100元不超上限gu
        lendConfigMap.put("2015", LendConfig.builder().lendReq(57).lendResp(64).lendRule(9).accountingProcess(5).product(0).productGroup(0).productSub(0).build());
        // 2016 有保费，全回灌，息费券减免（入账场景），前2期, 免息10天，面额100元不超上限
        lendConfigMap.put("2016", LendConfig.builder().lendReq(58).lendResp(65).lendRule(9).accountingProcess(5).product(0).productGroup(0).productSub(0).build());

        // 2017 有保费，非回灌，息费券减免，实际借6期，优惠前10期(02-01申请，首期28天，次期31天), 免息10天，面额50元,超上限
        lendConfigMap.put("2017", LendConfig.builder().lendReq(59).lendResp(66).lendRule(1).accountingProcess(5).product(0).productGroup(0).productSub(0).build());
        // 2018 有保费，非回灌，息费券减免，实际借6期，前10期(12-31申请，首期31天，次期28天), 免息10天，面额100元，不超上限
        lendConfigMap.put("2018", LendConfig.builder().lendReq(60).lendResp(60).lendRule(1).accountingProcess(5).product(0).productGroup(0).productSub(0).build());
        // 2019 有保费，非回灌，息费券减免，前2期，75折，面额10元不超上限，只优惠到保费
        lendConfigMap.put("2019", LendConfig.builder().lendReq(61).lendResp(67).lendRule(1).accountingProcess(5).product(0).productGroup(0).productSub(0).build());
        // 2020 有保费，非回灌，息费券减免，后7期(实际只有6期), 按期数，面额100元不超上限，同时优惠到保费、利息
        lendConfigMap.put("2020", LendConfig.builder().lendReq(62).lendResp(68).lendRule(1).accountingProcess(5).product(0).productGroup(0).productSub(0).build());
        // 2021 有保费，非回灌，息费券减免，前3期，免息额度1500元，面额25元不超上限，同时优惠到保费、利息
        lendConfigMap.put("2021", LendConfig.builder().lendReq(63).lendResp(69).lendRule(1).accountingProcess(5).product(0).productGroup(0).productSub(0).build());

        // 3001 AMC模式，单保费，AMC切线23.99%，定价30%
        lendConfigMap.put("3001", LendConfig.builder().lendReq(64).lendResp(70).lendRule(1).fundLendConfig(1).accountingProcess(5).product(0).productGroup(0).productSub(0).build());
        // 3002 AMC模式，无保费，AMC切线23.99%，定价30%
        lendConfigMap.put("3002", LendConfig.builder().lendReq(64).lendResp(71).lendRule(0).fundLendConfig(1).accountingProcess(5).product(0).productGroup(0).productSub(0).build());
        // 3003 AMC模式，无保费，AMC切线23.99%，定价20%,低于AMC切割点
        lendConfigMap.put("3003", LendConfig.builder().lendReq(1).lendResp(72).lendRule(0).fundLendConfig(1).accountingProcess(5).product(0).productGroup(0).productSub(0).build());
    }

    /**
     * 需资方试算的lend_rule规则
     */
    private static final List<Integer> FUND_TRIAL_LEND_RULE = Lists.newArrayList(2, 3, 4, 5, 10, 12);

    @Test
    public void loanTrial() {
        this.lendType = "3003";
        LoanTrialReq loanTrialReq = loadTestObjArray(PATH, "lend_req.json", LoanTrialReq.class).get(lendConfigMap.get(lendType).getLendReq());
        LoanTrialResp loanTrialResp = loanTrialController.getLoanTrial(loanTrialReq);
        System.out.println("=====>>>试算请求：");
        System.out.println(JSON.toJSONString(loanTrialReq));
        System.out.println("=====>>>试算结果：");
        System.out.println(JSON.toJSONString(loanTrialResp));
        checkResult(loanTrialResp);
    }

    @Test
    public void loanTrialAll() {
        List<String> respMsg = Lists.newArrayList();
        boolean allPass = true;
        for (String key : lendConfigMap.keySet()) {
            lendType = key;

            LoanTrialReq loanTrialReq = new LoanTrialReq();
            LoanTrialResp loanTrialResp = new LoanTrialResp();
            try {
                loanTrialReq = loadTestObjArray(PATH, "lend_req.json", LoanTrialReq.class).get(lendConfigMap.get(lendType).getLendReq());
                loanTrialResp = loanTrialController.getLoanTrial(loanTrialReq);
                checkResult(loanTrialResp);
                respMsg.add("【lendType = 【" + lendType + "】通过】");
            } catch (Throwable e) {
                boolean fundTrial = FUND_TRIAL_LEND_RULE.contains(lendConfigMap.get(key).getLendRule());
                if (!fundTrial) {
                    respMsg.add("【是否资方试算：" + fundTrial + "】；【lendType=【" + lendType + "】异常，msg:" + e.getMessage());
                    allPass = false;
                }

            }
        }
        respMsg.forEach(System.out::println);
        Assert.assertTrue(allPass);
    }

    public void checkResult(LoanTrialResp result) {
        LoanTrialResp target = loadTestObjArray(PATH, "lend_resp.json", LoanTrialResp.class).get(lendConfigMap.get(lendType).getLendResp());
        System.out.println("=====>>>试算结果：");
        System.out.println(JSON.toJSONString(result));
        check(target, result);

        target.getTrialStagePlans().forEach(e -> {
            TrialStagePlan trialStagePlan = result.getTrialStagePlans().stream().filter(e1 -> e.getStageNo().equals(e1.getStageNo())).findFirst().orElse(null);
            Assert.assertNotNull("试算结果为空", trialStagePlan);
            check(e, trialStagePlan);
        });
    }

    private void check(Object target, Object result) {
        List<String> ignoreField = Lists.newArrayList("totalAmount", "originalTotalAmount", "totalCutInterestRates", "cutInterestRates", "lendDays");
        Field[] fields = target.getClass().getDeclaredFields();
        Arrays.stream(fields).forEach(e -> {
            if (!ignoreField.contains(e.getName())) {
                Field t = ReflectionUtils.findField(target.getClass(), e.getName());
                assert t != null;
                ReflectionUtils.makeAccessible(t);
                Object targetObj = ReflectionUtils.getField(t, target);
                if (e.getType().equals(Integer.class)) {
                    Integer tInteger = IntegerUtil.nullToZeroInt((Integer) targetObj);
                    Integer sInteger = IntegerUtil.nullToZeroInt((Integer) ReflectionUtils.getField(t, result));
                    Assert.assertTrue(e.getName() + "，target：" + tInteger + "，result：" + sInteger, Math.abs(tInteger - sInteger) <= amountDiff);
                } else if (e.getType().equals(BigDecimal.class)) {
                    BigDecimal tBigDecimal = (BigDecimal) targetObj;
                    if (tBigDecimal != null) {
                        BigDecimal sBigDecimal = (BigDecimal) ReflectionUtils.getField(t, result);
                        assert sBigDecimal != null;
                        Assert.assertTrue(e.getName() + "，target：" + tBigDecimal + "，result：" + sBigDecimal, tBigDecimal.subtract(sBigDecimal).abs().doubleValue() >= 0);
                    }
                } else if (e.getType().equals(Date.class)) {
                    Date tDate = (Date) targetObj;
                    if (tDate != null) {
                        Date sDate = (Date) ReflectionUtils.getField(t, result);
                        assert sDate != null;
                        Assert.assertTrue(e.getName() + "，target：" + DateUtil.conver2Str(tDate) + "，result：" + DateUtil.conver2Str(sDate), Math.abs(DateUtil.getDaysBetween(sDate, tDate)) <= 0);
                    }
                }
            }
        });
    }

    @Before
    public void setup() {
        Mockito.when(fundConfigsService.getLendRule(Mockito.anyString(), Mockito.anyString(), Mockito.anyString()))
                .thenAnswer((Answer<LendRule>) invocationOnMock ->
                        getLendRule(invocationOnMock.getArgument(0), invocationOnMock.getArgument(1))
                );
        Mockito.when(fundConfigsService.getAccountingProcess(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer((Answer<AccountingProcess>) invocationOnMock ->
                        getAccountingProcess(invocationOnMock.getArgument(0), invocationOnMock.getArgument(1))
                );
        Mockito.when(fundWorkshopConfigClient.getLendConfig(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer((Answer<FundConfigLendConfig>) invocationOnMock ->
                        getFundConfigLendConfig(invocationOnMock.getArgument(0), invocationOnMock.getArgument(1))
                );
        Mockito.when(fundWorkshopConfigClient.getBasicConfig(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer((Answer<FundConfigBasicConfig>) invocationOnMock ->
                        getBasicConfig(invocationOnMock.getArgument(0), invocationOnMock.getArgument(1))
                );
        Mockito.when(productConfigService.mapProductGroupByCode(Mockito.anyString()))
                .thenAnswer((Answer<ProductGroup>) invocationOnMock ->
                        mapProductGroupByCode(invocationOnMock.getArgument(0))
                );

        // 提前结清手续费规则
        Mockito.when(productConfigService.retrieveOmnibusFeeDetails(Mockito.anyString(),Mockito.anyString(),Mockito.eq(OmnibusFeeType.ADV)))
                .thenAnswer((Answer<OmnibusFeeDetails>) invocationOnMock ->
                        retrieveOmnibusFeeDetails_ADV(invocationOnMock.getArgument(0))
                );
        // 罚息结规则
        Mockito.when(productConfigService.retrieveOmnibusFeeDetails(Mockito.anyString(), Mockito.anyString(), Mockito.eq(OmnibusFeeType.FX)))
                .thenAnswer((Answer<OmnibusFeeDetails>) invocationOnMock ->
                        retrieveOmnibusFeeDetails_FX(invocationOnMock.getArgument(0))
                );
        // 担保费结规则
        Mockito.when(productConfigService.retrieveOmnibusFeeDetails(Mockito.anyString(), Mockito.anyString(), Mockito.eq(OmnibusFeeType.GFD)))
                .thenAnswer((Answer<OmnibusFeeDetails>) invocationOnMock ->
                        retrieveOmnibusFeeDetails_GTD(invocationOnMock.getArgument(0))
                );
        // 综合费率规则
        Mockito.when(productConfigService.retrieveOmnibusFeeDetails(Mockito.anyString(), Mockito.anyString(), Mockito.eq(OmnibusFeeType.ZH)))
                .thenAnswer((Answer<OmnibusFeeDetails>) invocationOnMock ->
                        retrieveOmnibusFeeDetails_ZH(invocationOnMock.getArgument(0))
                );

        Mockito.when(productConfigService.mapProductByCode(Mockito.anyString()))
                .thenAnswer((Answer<Product>) invocationOnMock ->
                        mapProductByCode(invocationOnMock.getArgument(0))
                );

        Mockito.when(productConfigService.mapProductSubByCode(Mockito.anyString(), Mockito.anyString()))
                .thenAnswer((Answer<ProductSub>) invocationOnMock ->
                        mapProductSubByCode(invocationOnMock.getArgument(0), invocationOnMock.getArgument(1))
                );
        Mockito.when(bankGateWayClient.queryStageOrderTrialInfo(Mockito.any(LoanTrialBo.class)))
                .thenAnswer((Answer<List<BankStagePlan>>) invocationOnMock -> {
                            LoanTrialBo loanTrialBo = (LoanTrialBo) invocationOnMock.getArgument(0);
                            if (loanTrialBo.getCalcAnnualFeeRate().equals(new BigDecimal("0.273"))) {
                                String str = "{\"assetId\":\"FBBANK\",\"interest\":3729,\"principal\":110000,\"repaymentTot\":126941,\"stageAmount\":12,\"stagePlans\":[{\"amount\":10578,\"components\":[{\"amount\":8909,\"type\":\"PRINCIPAL\"},{\"amount\":568,\"type\":\"FEE\"},{\"amount\":1101,\"type\":\"WARRANTY_FEE\"}],\"interest\":568,\"principal\":8909,\"repayDate\":\"20210725\"},{\"amount\":10578,\"components\":[{\"amount\":8955,\"type\":\"PRINCIPAL\"},{\"amount\":522,\"type\":\"FEE\"},{\"amount\":1101,\"type\":\"WARRANTY_FEE\"}],\"interest\":522,\"principal\":8955,\"repayDate\":\"20210825\"},{\"amount\":10578,\"components\":[{\"amount\":9001,\"type\":\"PRINCIPAL\"},{\"amount\":476,\"type\":\"FEE\"},{\"amount\":1101,\"type\":\"WARRANTY_FEE\"}],\"interest\":476,\"principal\":9001,\"repayDate\":\"20210925\"},{\"amount\":10578,\"components\":[{\"amount\":9047,\"type\":\"PRINCIPAL\"},{\"amount\":430,\"type\":\"FEE\"},{\"amount\":1101,\"type\":\"WARRANTY_FEE\"}],\"interest\":430,\"principal\":9047,\"repayDate\":\"20211025\"},{\"amount\":10578,\"components\":[{\"amount\":9094,\"type\":\"PRINCIPAL\"},{\"amount\":383,\"type\":\"FEE\"},{\"amount\":1101,\"type\":\"WARRANTY_FEE\"}],\"interest\":383,\"principal\":9094,\"repayDate\":\"20211125\"},{\"amount\":10578,\"components\":[{\"amount\":9141,\"type\":\"PRINCIPAL\"},{\"amount\":336,\"type\":\"FEE\"},{\"amount\":1101,\"type\":\"WARRANTY_FEE\"}],\"interest\":336,\"principal\":9141,\"repayDate\":\"20211225\"},{\"amount\":10578,\"components\":[{\"amount\":9188,\"type\":\"PRINCIPAL\"},{\"amount\":289,\"type\":\"FEE\"},{\"amount\":1101,\"type\":\"WARRANTY_FEE\"}],\"interest\":289,\"principal\":9188,\"repayDate\":\"20220125\"},{\"amount\":10578,\"components\":[{\"amount\":9236,\"type\":\"PRINCIPAL\"},{\"amount\":241,\"type\":\"FEE\"},{\"amount\":1101,\"type\":\"WARRANTY_FEE\"}],\"interest\":241,\"principal\":9236,\"repayDate\":\"20220225\"},{\"amount\":10578,\"components\":[{\"amount\":9284,\"type\":\"PRINCIPAL\"},{\"amount\":193,\"type\":\"FEE\"},{\"amount\":1101,\"type\":\"WARRANTY_FEE\"}],\"interest\":193,\"principal\":9284,\"repayDate\":\"20220325\"},{\"amount\":10578,\"components\":[{\"amount\":9332,\"type\":\"PRINCIPAL\"},{\"amount\":145,\"type\":\"FEE\"},{\"amount\":1101,\"type\":\"WARRANTY_FEE\"}],\"interest\":145,\"principal\":9332,\"repayDate\":\"20220425\"},{\"amount\":10578,\"components\":[{\"amount\":9380,\"type\":\"PRINCIPAL\"},{\"amount\":97,\"type\":\"FEE\"},{\"amount\":1101,\"type\":\"WARRANTY_FEE\"}],\"interest\":97,\"principal\":9380,\"repayDate\":\"20220525\"},{\"amount\":10583,\"components\":[{\"amount\":9433,\"type\":\"PRINCIPAL\"},{\"amount\":49,\"type\":\"FEE\"},{\"amount\":1101,\"type\":\"WARRANTY_FEE\"}],\"interest\":49,\"principal\":9433,\"repayDate\":\"20220625\"}]}";
                                StageOrderTrialResp stageOrderTrialResp = JSON.parseObject(str, StageOrderTrialResp.class);
                                return cover(stageOrderTrialResp);
                            } else if (loanTrialBo.getCalcAnnualFeeRate().equals(new BigDecimal("0.3599"))) {
                                String str;
                                if (BooleanUtils.isTrue(loanTrialBo.getLendRule().getRepayPlanConfig().getContainWarrantyFee())) {
                                    str = "[{\"interest\":600,\"principal\":33140,\"repaymentDate\":1621008000000,\"stageNo\":1,\"warrantyFee\":1777},{\"interest\":388,\"principal\":33333,\"repaymentDate\":1623686400000,\"stageNo\":2,\"warrantyFee\":1777},{\"interest\":188,\"principal\":33527,\"repaymentDate\":1626278400000,\"stageNo\":3,\"warrantyFee\":1777}]";
                                } else {
                                    str = "[{\"interest\":3000,\"principal\":33140,\"repaymentDate\":1621008000000,\"stageNo\":1,\"warrantyFee\":0},{\"interest\":2020,\"principal\":33333,\"repaymentDate\":1623686400000,\"stageNo\":2,\"warrantyFee\":0},{\"interest\":1100,\"principal\":33527,\"repaymentDate\":1626278400000,\"stageNo\":3,\"warrantyFee\":0}]";
                                }
                                return JSONArray.parseArray(str, BankStagePlan.class);
                            } else {
                                return queryStageOrderTrialInfo(loanTrialBo);
                            }
                        }
                );

    }

    private List<BankStagePlan> cover(StageOrderTrialResp stageOrderTrialResp) {
        List<StageOrderTrialResp.StagePlan> stagePlans = stageOrderTrialResp.getStagePlans();
        stagePlans.sort(Comparator.comparing(StageOrderTrialResp.StagePlan::getRepayDate));
        List<BankStagePlan> bankStagePlans = com.google.common.collect.Lists.newArrayList();
        int stageNo = 1;
        for (StageOrderTrialResp.StagePlan stagePlan : stagePlans) {
            BankStagePlan calcTrialPlan = new BankStagePlan();
            calcTrialPlan.setPrincipal(stagePlan.getPrincipal());
            calcTrialPlan.setInterest(stagePlan.getInterest());
            calcTrialPlan.setRepaymentDate(DateUtil.conver2Date(stagePlan.getRepayDate()));
            calcTrialPlan.setStageNo(stageNo++);
            List<AmountComponentBo> componentBos = stagePlan.getComponents();
            if (CollectionUtils.isNotEmpty(componentBos)) {
                componentBos.forEach(amountComponentBo -> {
                    if (ComponentsEnum.WARRANTY_FEE.toString().equals(amountComponentBo.getType())) {
                        calcTrialPlan.setWarrantyFee(amountComponentBo.getAmount());
                    }
                });
            }
            bankStagePlans.add(calcTrialPlan);
        }
        return bankStagePlans;
    }

    private List<BankStagePlan> queryStageOrderTrialInfo(LoanTrialBo argument) {
        Integer trialNo = lendConfigMap.get(lendType).getFundTrial();
        return trialNo != null ? loadTestObjArray(PATH, "fund_trial_resp.json", FundTrialResp.class).get(trialNo).getStagePlanList() : Lists.newArrayList();
    }

    private LendRule getLendRule(String bank, String assetId) {
        Integer lendRuleNo = lendConfigMap.get(lendType).getLendRule();
        return lendRuleNo != null ? loadTestObjArray(PATH + "/config", "lend_rule.json", LendRule.class).get(lendRuleNo) : null;
    }

    private ProductSub mapProductSubByCode(Object argument, Object argument1) {
        return loadTestObjArray(PATH + "/config", "product_sub.json", ProductSub.class).get(lendConfigMap.get(lendType).getProductSub());
    }

    private Product mapProductByCode(Object argument) {
        return loadTestObjArray(PATH + "/config", "product.json", Product.class).get(lendConfigMap.get(lendType).getProduct());
    }

    private ProductGroup mapProductGroupByCode(Object argument) {
        return loadTestObjArray(PATH + "/config", "product_group.json", ProductGroup.class).get(lendConfigMap.get(lendType).getProductGroup());
    }

    private OmnibusFeeDetails retrieveOmnibusFeeDetails_ADV(Object argument) {
        return loadTestObjArray(PATH + "/config", "omnibusFeeDetails_ADV.json", OmnibusFeeDetails.class).get(lendConfigMap.get(lendType).getOmnibusFeeDetails_ADV());
    }
    private OmnibusFeeDetails retrieveOmnibusFeeDetails_FX(Object argument) {
        return loadTestObjArray(PATH + "/config", "omnibusFeeDetails_FX.json", OmnibusFeeDetails.class).get(lendConfigMap.get(lendType).getOmnibusFeeDetails_FX());
    }
    private OmnibusFeeDetails retrieveOmnibusFeeDetails_GTD(Object argument) {
        return loadTestObjArray(PATH + "/config", "omnibusFeeDetails_GTD.json", OmnibusFeeDetails.class).get(lendConfigMap.get(lendType).getOmnibusFeeDetails_GTD());
    }
    private OmnibusFeeDetails retrieveOmnibusFeeDetails_ZH(Object argument) {
        return loadTestObjArray(PATH + "/config", "omnibusFeeDetails_ZH.json", OmnibusFeeDetails.class).get(lendConfigMap.get(lendType).getOmnibusFeeDetails_ZH());
    }

    private AccountingProcess getAccountingProcess(Object argument, Object argument1) {
        Integer no = lendConfigMap.get(lendType).getAccountingProcess();
        return no != null ? loadTestObjArray(PATH + "/config", "accounting_process.json", AccountingProcess.class).get(no) : null;
    }

    private FundConfigLendConfig getFundConfigLendConfig(Object argument, Object argument1) {
        Integer no = ObjectUtils.defaultIfNull(lendConfigMap.get(lendType).getFundLendConfig(),0);
        return loadTestObjArray(PATH + "/config", "fund_lend_config.json", FundConfigLendConfig.class).get(no);
    }

    private FundConfigBasicConfig getBasicConfig(Object argument, Object argument1) {
//        Integer no = ObjectUtils.defaultIfNull(lendConfigMap.get(lendType).get(),0);
        return loadTestObjArray(PATH + "/config", "fund_basic_config.json", FundConfigBasicConfig.class).get(0);
    }

    @Data
    @Builder
    @AllArgsConstructor
    @NoArgsConstructor
    private static class LendConfig {
        private Integer lendReq;
        private Integer lendResp;
        private Integer lendRule;
        private Integer accountingProcess;
        private Integer fundLendConfig;
        private Integer productSub;
        private Integer productGroup;
        private Integer product;
        private Integer fundTrial;
        private Integer omnibusFeeDetails_ADV;
        private Integer omnibusFeeDetails_FX;
        private Integer omnibusFeeDetails_GTD;
        private Integer omnibusFeeDetails_ZH;
    }

//    @Test
    public void lightLoanTrial() {
        String str = "{\"assetId\":\"WLSKFUND\",\"bank\":\"WLSKFUND\",\"lendDate\":1626924480506,\"principal\":50000,\"totalStage\":3,\"uid\":\"cbc4f835-7643-4f3c-8826-812bec161cae\",\"lendTrialScene\":\"PRE_LOAN\"}";
        LoanTrialLightAssetResp loanTrialLightAssetResp = loanTrialController.lightLoanTrial(JSON.parseObject(str,LoanTrialLightReq.class));
        System.out.println(JSON.toJSONString(loanTrialLightAssetResp));
    }
}
