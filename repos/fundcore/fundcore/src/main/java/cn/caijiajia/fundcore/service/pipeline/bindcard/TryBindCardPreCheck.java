package cn.caijiajia.fundcore.service.pipeline.bindcard;

import cn.caijiajia.bankgateway.common.bo.TryBindCardReq;
import cn.caijiajia.bizflow.common.api.ProcessContext;
import cn.caijiajia.bizflow.common.api.ProcessResult;
import cn.caijiajia.fundcore.bo.common.BindCardBo;
import cn.caijiajia.fundcore.bo.common.BindCardListResult;
import cn.caijiajia.fundcore.bo.common.CardInfoBean;
import cn.caijiajia.fundcore.constant.decision.DecisionInputConstant;
import cn.caijiajia.fundcore.constant.gw.GwParamKeyConstant;
import cn.caijiajia.fundcore.enums.StatusEnum;
import cn.caijiajia.fundcore.enums.TransCodeEnum;
import cn.caijiajia.fundcore.service.fundcore.bindcard.BindCardService;
import cn.caijiajia.fundcore.service.fundcore.common.ValidationLogService;
import cn.caijiajia.fundcore.service.gateway.fundgw.FundGatewayAdaptor;
import cn.caijiajia.fundcore.service.gateway.obtaindata.card.ObtainCardService;
import cn.caijiajia.fundcore.service.pipeline.AutoNameProcess;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@Component
public class TryBindCardPreCheck extends AutoNameProcess<BindCardBo> {

    @Autowired
    private BindCardService bindCardService;
    @Autowired
    private FundGatewayAdaptor fundGatewayAdaptor;
    @Autowired
    private ValidationLogService validationLogService;
    @Autowired
    private ObtainCardService obtainCardService;
    @Autowired
    private static final Map<String,String> bankNoMap = new HashMap<>(144);

    static {
        bankNoMap.put("保定银行","BOBD");
        bankNoMap.put("北京农商银行","BJRCB");
        bankNoMap.put("北京银行","BOB");
        bankNoMap.put("沧州银行","BOCZ");
        bankNoMap.put("成都银行","BOCD");
        bankNoMap.put("承德银行","CDB");
        bankNoMap.put("大连农商行","DLRCB");
        bankNoMap.put("大连银行","BODL");
        bankNoMap.put("德州银行","DZB");
        bankNoMap.put("东莞银行","DGCB");
        bankNoMap.put("东亚银行","BEA");
        bankNoMap.put("东营银行","DYCCB");
        bankNoMap.put("鄂尔多斯银行","ORDOS");
        bankNoMap.put("福建农信","FJNX");
        bankNoMap.put("抚顺银行","BOFS");
        bankNoMap.put("阜新银行","BOFX");
        bankNoMap.put("富滇银行","FDB");
        bankNoMap.put("甘肃银行","BOGS");
        bankNoMap.put("工商银行","ICBC");
        bankNoMap.put("广东南粤银行","GDNYB");
        bankNoMap.put("广东农信","GDNX");
        bankNoMap.put("广发银行","GDB");
        bankNoMap.put("广西省农信社","GXNX");
        bankNoMap.put("广州银行","GZCB");
        bankNoMap.put("贵阳银行","BOGY");
        bankNoMap.put("贵州银行","BOGZ");
        bankNoMap.put("桂林银行","BOGL");
        bankNoMap.put("哈尔滨银行","BOHRB");
        bankNoMap.put("韩亚银行","HANABANK");
        bankNoMap.put("汉口银行","HKB");
        bankNoMap.put("杭州银行","HZB");
        bankNoMap.put("恒丰银行","EGB");
        bankNoMap.put("衡水银行","BOHS");
        bankNoMap.put("葫芦岛银行","BOHLD");
        bankNoMap.put("湖北银行","HBCL");
        bankNoMap.put("湖州银行","BOHZ");
        bankNoMap.put("花旗银行","CITIB");
        bankNoMap.put("华融湘江银行","BOXJ");
        bankNoMap.put("华夏银行","HXB");
        bankNoMap.put("徽商银行","HSB");
        bankNoMap.put("汇丰银行","HSBC");
        bankNoMap.put("吉林银行","BOJL");
        bankNoMap.put("济宁银行","BOJN");
        bankNoMap.put("建设银行","CCB");
        bankNoMap.put("江苏银行","JSB");
        bankNoMap.put("江苏长江商业银行","CJCCB");
        bankNoMap.put("江西银行","BONC");
        bankNoMap.put("江阴农商银行","JYRCB");
        bankNoMap.put("交通银行","BCOM");
        bankNoMap.put("金华银行","JHCCB");
        bankNoMap.put("锦州银行","JZB");
        bankNoMap.put("晋商银行","BOJS");
        bankNoMap.put("九江银行","JJCCB");
        bankNoMap.put("昆仑银行","BOKL");
        bankNoMap.put("昆山农商银行","KSRCB");
        bankNoMap.put("莱商银行","LWB");
        bankNoMap.put("兰州银行","LZCB");
        bankNoMap.put("辽阳银行","LYCB");
        bankNoMap.put("临商银行","LSB");
        bankNoMap.put("龙江银行","BOLJ");
        bankNoMap.put("泸州银行","LZCCB");
        bankNoMap.put("洛阳银行","BOLY");
        bankNoMap.put("蒙商银行","BSB");
        bankNoMap.put("南京银行","NJCB");
        bankNoMap.put("宁波银行","NBCB");
        bankNoMap.put("宁夏银行","BONX");
        bankNoMap.put("农业银行","ABC");
        bankNoMap.put("攀枝花商业银行","PZHCCB");
        bankNoMap.put("盘锦银行","PJCCB");
        bankNoMap.put("平安银行","PAB");
        bankNoMap.put("平顶山银行","BOPDS");
        bankNoMap.put("浦发银行","SPDB");
        bankNoMap.put("齐鲁银行","QLB");
        bankNoMap.put("齐商银行","QSB");
        bankNoMap.put("秦皇岛银行","BOQHD");
        bankNoMap.put("青岛银行","QDCCB");
        bankNoMap.put("泉州银行","BOQZ");
        bankNoMap.put("日照银行","RZB");
        bankNoMap.put("三湘银行","CSXB");
        bankNoMap.put("厦门国际银行","XMIB");
        bankNoMap.put("厦门银行","BOXM");
        bankNoMap.put("山西银行（原大同）","DTB");
        bankNoMap.put("山西银行（原晋城）","JCCB");
        bankNoMap.put("山西银行（原晋中）","JZCB");
        bankNoMap.put("山西银行（原阳泉）","YQCCB");
        bankNoMap.put("上海银行","BOS");
        bankNoMap.put("盛京银行","BOSJ");
        bankNoMap.put("石嘴山银行","SZSCCB");
        bankNoMap.put("四川天府银行","NCCCB");
        bankNoMap.put("苏州银行","BOSZ");
        bankNoMap.put("遂宁银行","SNCCB");
        bankNoMap.put("台州银行","BOTZ");
        bankNoMap.put("泰安银行","TAB");
        bankNoMap.put("唐山银行","TSCCB");
        bankNoMap.put("天津农商银行","TJRCB");
        bankNoMap.put("天津银行","TJCB");
        bankNoMap.put("铁岭银行","BOTL");
        bankNoMap.put("威海商业银行","WHCCB");
        bankNoMap.put("潍坊银行","WFCCB");
        bankNoMap.put("温州银行","WZCB");
        bankNoMap.put("西安银行","BOXIA");
        bankNoMap.put("西藏银行","TIBET");
        bankNoMap.put("新韩银行","SHBANK");
        bankNoMap.put("新疆汇和银行","BOHH");
        bankNoMap.put("邢台银行","XTB");
        bankNoMap.put("兴业银行","CIB");
        bankNoMap.put("烟台银行","YTCB");
        bankNoMap.put("鄞州银行","BEEB");
        bankNoMap.put("营口沿海银行","YKYH");
        bankNoMap.put("营口银行","BOYK");
        bankNoMap.put("邮政储蓄","POST");
        bankNoMap.put("邮储银行","POST");
        bankNoMap.put("云南红塔银行","YNHT");
        bankNoMap.put("枣庄银行","BOZZ");
        bankNoMap.put("张家口银行","ZJKCCB");
        bankNoMap.put("长安银行","CHAB");
        bankNoMap.put("长沙银行","BOCS");
        bankNoMap.put("招商银行","CMB");
        bankNoMap.put("浙江稠州银行","CZCB");
        bankNoMap.put("浙江民泰商业银行","ZJMTB");
        bankNoMap.put("浙江泰隆银行","ZJTLCB");
        bankNoMap.put("郑州银行","BOZJ");
        bankNoMap.put("中国光大银行","CEB");
        bankNoMap.put("中国民生银行","CMBC");
        bankNoMap.put("中国银行","BOC");
        bankNoMap.put("中信银行","CITIC");
        bankNoMap.put("中原银行","ZYB");
        bankNoMap.put("重庆农商行","CQRCB");
        bankNoMap.put("重庆银行","CQCB");
    }

    @Override
    protected ProcessResult doProcess(ProcessContext<BindCardBo> context, BindCardBo bindCardBo) {
        log.info("绑卡前置校验PROCESS开始，请求参数：{}", bindCardBo);

        TryBindCardReq tryBindCardReq = bindCardBo.getTryBindCardReq();

        //1.调用资方查询绑卡列表接口
        JSONObject jsonObject = new JSONObject();
        jsonObject.put(GwParamKeyConstant.UID,tryBindCardReq.getUid());
        BindCardListResult result = fundGatewayAdaptor.sendMsg(tryBindCardReq.getBank(), TransCodeEnum.BOUND_CARDLIST_QUERY, jsonObject.toJSONString(), BindCardListResult.class);
        String cardNo = tryBindCardReq.getCardNo();
        if (result!=null) {
            String prefix = cardNo.substring(0, 4);
            String suffix = cardNo.substring(cardNo.length() - 4);
            //卡号前四，后四相同，以及银行编码相同，判定为同一张卡
            for (int i = 0; i < result.getUserBindCardList().size(); i++) {
                CardInfoBean cardInfoBean = result.getUserBindCardList().get(i);
                if (prefix.equals(cardInfoBean.getCardStartNo()) &&
                        suffix.equals(cardInfoBean.getCardNoShort()) &&
                        bankNoMap.getOrDefault(cardInfoBean.getBankName(),"").equals(cardInfoBean.getBankNo())) {
                    bindCardBo.setTryBindCardResp(bindCardService.buildBindCardSuccessResp(false));
                    context.addFact(DecisionInputConstant.FACT_CHECK_BIND_CARD_RESULT, StatusEnum.SUCCESS);
                    validationLogService.synBindCardInfo(tryBindCardReq, cardInfoBean.getCardId());
                    return createSuccessProcessResult();
                }
            }
        }
        bindCardBo.setTryBindCardReq(tryBindCardReq);
        context.addFact(DecisionInputConstant.FACT_CHECK_BIND_CARD_RESULT, StatusEnum.FAIL);
        return createSuccessProcessResult();
    }

    @Override
    public String getName() {
        return this.getClass().getSimpleName();
    }

}
