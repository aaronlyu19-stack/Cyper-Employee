package cn.caijiajia.channelcore.openapi.handle.htjr;

import cn.caijiajia.channelcore.service.common.gray.CustomerCenterGrayService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.BindCardWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.LendTrailLogWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.BindCard;
import cn.caijiajia.channelcore.dal.mybatis.model.LendOrderExt;
import cn.caijiajia.channelcore.dal.mybatis.model.LendTrailLog;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.difference.defaults.handle.credit.QueryCreditHandlerService;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditRequest;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.QueryCreditResponse;
import cn.caijiajia.channelcore.enums.ChannelBusinessErrorEnum;
import cn.caijiajia.channelcore.exception.BizException;
import cn.caijiajia.channelcore.exception.ServiceException;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.facade.Response;
import cn.caijiajia.channelcore.module.remoting.AbsRestFulHandlerService;
import cn.caijiajia.channelcore.module.remoting.annotation.RestFulHandler;
import cn.caijiajia.channelcore.openapi.constant.htjr.HtjrRepayMethod;
import cn.caijiajia.channelcore.openapi.constant.htjr.HtjrVerifyResult;
import cn.caijiajia.channelcore.openapi.constant.htjr.HtjrVerifySceneType;
import cn.caijiajia.channelcore.openapi.constant.htjr.HtjrVerifyType;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrVerifyTypeQueryRequest;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrVerifyTypeQueryResponse;
import cn.caijiajia.channelcore.service.common.card.ICardBasicService;
import cn.caijiajia.channelcore.service.common.lend.ILendBasicService;
import cn.caijiajia.channelcore.service.consts.CardSignStatusEnum;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import cn.caijiajia.channelcore.utils.DateUtil;
import cn.caijiajia.personas.common.resp.UserApplyInfoResp;
import com.google.common.collect.Lists;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;
import java.util.Objects;

/**
 * 鉴权方式查询
 *
 * @author wuxiaoxing
 * @date 2024/5/14 13:49
 */
@RestFulHandler(name = "htjrVerifyTypeQuery", describe = "【接口】鉴权方式查询")
public class HtjrVerifyTypeQueryHandler extends AbsRestFulHandlerService<HtjrVerifyTypeQueryRequest, HtjrVerifyTypeQueryResponse> {

    @Autowired
    private QueryCreditHandlerService queryCreditHandlerService;
    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;
    @Autowired
    private ILendBasicService lendBasicService;
    @Autowired
    private ICardBasicService cardBasicService;
    @Autowired
    private LendTrailLogWrapMapper lendTrailLogWrapMapper;
    @Autowired
    private CustomerCenterGrayService customerCenterGrayService;
    @Resource
    private BindCardWrapMapper bindCardWrapMapper;

    /**
     * 根据业务需求，对传入的请求参数进行验证。
     * 此方法旨在对接收到的HtjrVerifyTypeQueryRequest请求进行验证，确保请求参数的合法性和完整性。
     * 如果参数不合法，应抛出BizException异常，以提示调用方进行相应的处理。
     *
     * @param htjrVerifyTypeQueryRequest 需要验证的请求参数对象，包含具体的查询条件。
     * @throws BizException 如果参数验证失败，抛出此业务异常。
     */
    @Override
    public void verifyParameter(HtjrVerifyTypeQueryRequest htjrVerifyTypeQueryRequest) throws BizException {
    }

    /**
     * 处理特定类型的核身查询请求。
     * 根据请求的场景类型，执行不同的核身逻辑，最终决定是否通过核身，并可能需要进一步验证。
     *
     * @param htjrVerifyTypeQueryRequest 核身类型查询请求，包含用户ID、场景类型、还款方式等信息。
     * @return HtjrVerifyTypeQueryResponse 核身类型查询响应，包含核身结果和可能需要的进一步验证类型。
     * @throws ServiceException 如果处理过程中出现服务异常。
     */
    @Override
    public HtjrVerifyTypeQueryResponse handle(HtjrVerifyTypeQueryRequest htjrVerifyTypeQueryRequest) throws ServiceException {
        HtjrVerifyTypeQueryResponse htjrVerifyTypeQueryResponse = new HtjrVerifyTypeQueryResponse();
        // 默认设置核身结果为通过
        htjrVerifyTypeQueryResponse.setResult(HtjrVerifyResult.PASS.name());

        List<String> verifyList = Lists.newArrayList();

        // 根据用户ID和路由名称查询已通过的用户申请信息
        UserApply userApply = userApplyWrapMapper.getUserApplyPassByCuid(htjrVerifyTypeQueryRequest.getUserId(), SystemConstant.HTJR_ROUTENAME);
        if (Objects.isNull(userApply)) {
            // 如果没有找到通过的申请信息，设置核身结果为拒绝
            htjrVerifyTypeQueryResponse.setResult(HtjrVerifyResult.REFUSE.name());
            htjrVerifyTypeQueryResponse.setResultDetail("不存在通过的授信");
            return htjrVerifyTypeQueryResponse;
        }

        BindCard bindCard = bindCardWrapMapper.getCardBySerial(SystemConstant.HTJR_ROUTENAME, htjrVerifyTypeQueryRequest.getUserId(), htjrVerifyTypeQueryRequest.getBankCardId());

        // 根据场景类型进行不同的核身逻辑处理
        HtjrVerifySceneType verifySceneType = HtjrVerifySceneType.valueOf(htjrVerifyTypeQueryRequest.getSceneType());
        switch (verifySceneType) {
            case LOAN:

                PreconditionUtil.checkArgument(StringUtils.isNotBlank(htjrVerifyTypeQueryRequest.getRepayMethod()),
                        () -> new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "还款方式不能为空"));

                PreconditionUtil.checkArgument(StringUtils.isNotBlank(htjrVerifyTypeQueryRequest.getLoanUse()),
                        () -> new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "借款用途不能为空"));

                PreconditionUtil.checkArgument(Objects.nonNull(htjrVerifyTypeQueryRequest.getLoanAmount()),
                        () -> new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "借款金额不能为空"));

                PreconditionUtil.checkArgument(Objects.nonNull(htjrVerifyTypeQueryRequest.getTotalTerm()),
                        () -> new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "借款期数不能为空"));


                // 检查还款方式是否支持，如果不支持，设置核身结果为拒绝
                if (!HtjrRepayMethod.FIXED_INSTALLMENT.name().equals(htjrVerifyTypeQueryRequest.getRepayMethod())) {
                    htjrVerifyTypeQueryResponse.setResult(HtjrVerifyResult.REFUSE.name());
                    htjrVerifyTypeQueryResponse.setResultDetail("不支持的还款方式");
                    return htjrVerifyTypeQueryResponse;
                }

                // 进行额度和期数的校验，如果不符合，设置核身结果为拒绝
                QueryCreditRequest queryCreditRequest = new QueryCreditRequest();
                queryCreditRequest.setUserId(htjrVerifyTypeQueryRequest.getUserId());
                queryCreditRequest.setApplyNo(userApply.getSerial());
                QueryCreditResponse queryCreditResponse = queryCreditHandlerService.handle(queryCreditRequest);
                if (queryCreditResponse.getMaxAmount() < htjrVerifyTypeQueryRequest.getLoanAmount()) {
                    htjrVerifyTypeQueryResponse.setResult(HtjrVerifyResult.REFUSE.name());
                    htjrVerifyTypeQueryResponse.setResultDetail("可用额度不足");
                    return htjrVerifyTypeQueryResponse;
                }
                if (!queryCreditResponse.getLoanTerm().contains(htjrVerifyTypeQueryRequest.getTotalTerm())) {
                    htjrVerifyTypeQueryResponse.setResult(HtjrVerifyResult.REFUSE.name());
                    htjrVerifyTypeQueryResponse.setResultDetail("不支持的期数");
                    return htjrVerifyTypeQueryResponse;
                }

                // 校验是否进行了借款试算，如果没有，设置核身结果为拒绝
                LendTrailLog lendTrailLog = lendTrailLogWrapMapper.getLendTrailLogByCuidAndChannelLatest(userApply.getCuid(), userApply.getChannel());
                if (Objects.isNull(lendTrailLog)) {
                    htjrVerifyTypeQueryResponse.setResult(HtjrVerifyResult.REFUSE.name());
                    htjrVerifyTypeQueryResponse.setResultDetail("未调用借款试算");
                    return htjrVerifyTypeQueryResponse;
                }

                // 调用远程服务，查询用户申请信息
                List<UserApplyInfoResp> userApplyInfo = customerCenterGrayService.getUserApplyInfo(userApply.getChannel(),userApply.getUid());
                // 获取查询结果的第一条信息
                UserApplyInfoResp userApplyInfoResp = userApplyInfo.get(0);
                // 获取身份证有效期结束日期
                String cardValidDateEnd = userApplyInfoResp.getCardValidDateEnd();
                if (BooleanUtils.isTrue(judgeOverdue(cardValidDateEnd))) {
                    htjrVerifyTypeQueryResponse.setResult(HtjrVerifyResult.VERIFY.name());
                    verifyList.add(HtjrVerifyType.ID_CARD_OCR.name());
                }

                if(StringUtils.isBlank(userApplyInfoResp.getMarriage()) ||
                        StringUtils.isBlank(userApplyInfoResp.getAcademic()) ||
                        StringUtils.isBlank(userApplyInfoResp.getCloseMobile()) ||
                        StringUtils.isBlank(userApplyInfoResp.getCommonMobile()) ||
                        StringUtils.isBlank(userApplyInfoResp.getAddress())){
                    htjrVerifyTypeQueryResponse.setResult(HtjrVerifyResult.VERIFY.name());
                    verifyList.add(HtjrVerifyType.BASICINFO_FILL.name());
                }

                if (Objects.isNull(bindCard)) {
                    htjrVerifyTypeQueryResponse.setResult(HtjrVerifyResult.VERIFY.name());
                    verifyList.add(HtjrVerifyType.SMS_BANK_CARD.name());
                } else {
                    BindCard lendBindCard = cardBasicService.queryByCuidAndChannelAndCardIdAndAsseBankAndSignStatus(htjrVerifyTypeQueryRequest.getUserId(),
                            userApply.getChannel(), bindCard.getCardId(), lendTrailLog.getBank(), CardSignStatusEnum.Y.name());
                    if (Objects.isNull(lendBindCard)) {
                        htjrVerifyTypeQueryResponse.setResult(HtjrVerifyResult.VERIFY.name());
                        verifyList.add(HtjrVerifyType.SMS_BANK_CARD.name());
                    }
                }

                break;
            case REPAY:
                List<String> loanNoList = htjrVerifyTypeQueryRequest.getLoanNo();
                PreconditionUtil.checkArgument(CollectionUtils.isNotEmpty(loanNoList),
                        () -> new BizException(ChannelBusinessErrorEnum.PARAM_ERROR.getCode(), "借款单号不能为空"));
                for (String loanNo : loanNoList) {
                    LendOrderExt lendOrderExt = lendBasicService.queryExtBySerialAndChannel(loanNo, SystemConstant.HTJR_ROUTENAME);
                    if (Objects.isNull(bindCard)) {
                        htjrVerifyTypeQueryResponse.setResult(HtjrVerifyResult.VERIFY.name());
                        verifyList.add(HtjrVerifyType.SMS_BANK_CARD.name());
                    }else{
                        BindCard lendBindCard = cardBasicService.queryByCuidAndChannelAndCardIdAndAsseBankAndSignStatus(htjrVerifyTypeQueryRequest.getUserId(),
                                userApply.getChannel(), bindCard.getCardId(), lendOrderExt.getBank(), CardSignStatusEnum.Y.name());
                        if (Objects.isNull(lendBindCard)) {
                            htjrVerifyTypeQueryResponse.setResult(HtjrVerifyResult.VERIFY.name());
                            verifyList.add(HtjrVerifyType.SMS_BANK_CARD.name());
                        }
                    }
                }
                break;
        }

        htjrVerifyTypeQueryResponse.setVerifyList(verifyList);
        return htjrVerifyTypeQueryResponse;
    }

    private Boolean judgeOverdue(String cardValidDateEnd) {
        if (StringUtils.isEmpty(cardValidDateEnd)) {
            return true;
        }

        if (cardValidDateEnd.contains(DateUtil.LONG_TERM_DESC)
                || cardValidDateEnd.equals(DateUtil.LONG_TERM_VALUE)
                || cardValidDateEnd.equals(DateUtil.LONG_TERM_FORMAT_VALUE)) {
            return false;
        }

        Date end = DateUtil.fromStr(cardValidDateEnd, DateUtil.THIRD_DATE_FORMAT);
        if (end.before(new Date())) {
            return true;
        }

        return false;
    }

    /**
     * 请求转换
     *
     * @param request 请求
     * @return 装换后对象
     */
    @Override
    public Object convertToDo(Request request) {
        return null;
    }

    /**
     * 响应转换
     *
     * @param o 响应
     * @return 装换后对象
     */
    @Override
    public Response convertToDto(Object o) {
        return null;
    }
}
