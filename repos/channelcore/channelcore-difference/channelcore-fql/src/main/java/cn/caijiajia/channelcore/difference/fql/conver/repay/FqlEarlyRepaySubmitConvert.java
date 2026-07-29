package cn.caijiajia.channelcore.difference.fql.conver.repay;

import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrder;
import cn.caijiajia.channelcore.difference.fql.conver.FqlGroovyHttpConvertor;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.repay.FqlEarlyRepaySubmitRequest;
import cn.caijiajia.channelcore.difference.fql.entity.webvo.repay.FqlRepaySubmitResponse;
import cn.caijiajia.channelcore.difference.fql.exception.ParamConvertException;
import cn.caijiajia.channelcore.entity.webvo.defaults.RepaySubmitRequest;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.integration.http.feign.loan.LoanDelegator;
import cn.caijiajia.channelcore.module.remoting.annotation.HttpHandlerConvertor;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.util.ValidateUtil;
import cn.caijiajia.loan.common.resp.order.StageOrdersResp;
import cn.caijiajia.repayengine.common.enums.RepayWay;
import com.alibaba.fastjson.JSON;
import com.google.common.collect.Lists;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

import static cn.caijiajia.channelcore.constants.SystemConstant.FQL_ROUTENAME;

@HttpHandlerConvertor(routeName = FQL_ROUTENAME, routeKey = "earlyRepaySubmit")
public class FqlEarlyRepaySubmitConvert extends FqlGroovyHttpConvertor {

    @Resource
    private ICardBasicService cardBasicService;

    @Autowired
    private ILendBasicService lendBasicService;

    @Autowired
    private LoanDelegator loanDelegator;

    @Override
    public Request convertorToRequest(Object obj) {
        FqlEarlyRepaySubmitRequest fqlEarlyRepaySubmitRequest = JSON.parseObject(obj.toString(), FqlEarlyRepaySubmitRequest.class);
        ValidateUtil.validate(fqlEarlyRepaySubmitRequest);
        HttpReqContextLocal.get().getArguments().put("fqlEarlyRepaySubmitRequest", fqlEarlyRepaySubmitRequest);
        return fqlEarlyRepaySubmitRequest;
    }


    @Override
    public Response convertToDto(Object obj) {
        FqlEarlyRepaySubmitRequest fqlEarlyRepaySubmitRequest = (FqlEarlyRepaySubmitRequest) HttpReqContextLocal.getArgs().get("fqlEarlyRepaySubmitRequest");
        return FqlRepaySubmitResponse.builder().partnerTransId("H"+fqlEarlyRepaySubmitRequest.getFqlTransId()).build();
    }


}
