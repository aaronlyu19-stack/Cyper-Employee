package cn.caijiajia.channelcore.openapi.convert.htjr;

import cn.caijiajia.channelcore.config.exception.ParamCheckException;
import cn.caijiajia.channelcore.config.service.difference.IConvertService;
import cn.caijiajia.channelcore.constants.SystemConstant;
import cn.caijiajia.channelcore.dal.mybatis.dao.proce.UserApplyWrapMapper;
import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;
import cn.caijiajia.channelcore.entity.RestFulRequestBody;
import cn.caijiajia.channelcore.entity.webvo.DefaultResponseBody;
import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.facade.Request;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrFileInfo;
import cn.caijiajia.channelcore.openapi.entity.htjr.HtjrRelationInfo;
import cn.caijiajia.channelcore.openapi.service.htjr.HtjrBeforeLendSubmitServiceImpl;
import cn.caijiajia.channelcore.service.util.PreconditionUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONPath;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.BooleanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;



/**
 * <pre>
 * oppo用户进件补充信息
 * </pre>
 *
 * @author xiayu
 */

/**
 *
 */
@Service
@Slf4j
public class HtjrSupplyDataConvertServiceImpl implements IConvertService {
    @Autowired
    private HtjrCreditApplyConvertServiceImpl htjrCreditApplyConvertService;

    @Autowired
    private UserApplyWrapMapper userApplyWrapMapper;

    @Autowired
    private HtjrBeforeLendSubmitServiceImpl htjrBeforeLendSubmitService;

    @Override
    public String scene() {
        return "htjrSupplyData";
    }

    /**
     * 将内部请求对象转换为信用申请的请求对象。
     * 此方法用于处理特定业务逻辑，即将内部的请求对象转换为信用申请所需的特定格式请求对象。
     * 这种转换是必要的，因为内部请求对象可能不满足外部服务（如信用申请服务）所需的格式或数据要求。
     * 通过此方法，可以对请求数据进行预处理和增强，确保发送给外部服务的请求是完整且符合要求的。
     *
     * @param req 内部请求对象，可能包含与信用申请相关的数据。
     * @param requestBody 用于信用申请的请求体，此请求体应包含所有必要的信用申请信息。
     * @return 返回处理后的信用申请请求对象，该对象已准备好发送给外部信用申请服务。
     */
    @Override
    public Request convertorToRequest(Object req, RestFulRequestBody requestBody) {
        CreditApplyRequest creditApplyRequest = (CreditApplyRequest) requestBody;
        //处理活体照片、ocr、联系人信息
        checkAndEnhanceParam(req, creditApplyRequest);
        return creditApplyRequest;
    }

    /**
     * 将响应数据转换为DTO（数据传输对象）。
     * 此方法用于处理特定类型的响应转换，其中涉及到将申请编号应用于响应数据的特定字段。
     *
     * @param responseBody 表示响应体的默认结构，可能包含一些通用的响应信息。
     * @param resp 原始响应对象，需要对其进行转换或修改以适应DTO的结构。
     * @param request 表示请求的对象，这里被强制转换为特定类型的请求，以便从中提取必要的信息。
     * @return 返回转换后的响应对象，该对象已准备好被进一步处理或返回给客户端。
     */
    @Override
    public Object convertToDto(DefaultResponseBody responseBody, Object resp, Request request) {
        CreditApplyRequest creditApplyRequest = (CreditApplyRequest) request;
        JSONPath.set(resp,"$.data.outOrderNo",creditApplyRequest.getApplyNo());
       return resp;
    }


    private void checkAndEnhanceParam(Object req, CreditApplyRequest creditApplyRequest) {
        log.warn("applyNo[{}],enhanceCreditInfo", creditApplyRequest.getApplyNo());
        String string = req.toString();
        // 联系人信息
        String relationInfoStr = JSONPath.read(string, "$.params.relationInfos", String.class);
        List<HtjrRelationInfo> relationInfos = JSON.parseArray(relationInfoStr, HtjrRelationInfo.class);
        if(CollectionUtils.isNotEmpty(relationInfos)) {
            // 补充联系人信息
            htjrCreditApplyConvertService.enhanceContactInfo(relationInfos, creditApplyRequest);
        }

        String fileInfosStr = JSONPath.read(string, "$.params.fileInfos", String.class);
        List<HtjrFileInfo> fileInfos = JSON.parseArray(fileInfosStr, HtjrFileInfo.class);
        UserApply ua = userApplyWrapMapper.getUserApplyPassByCuid(creditApplyRequest.getUserId(), SystemConstant.HTJR_ROUTENAME);
        PreconditionUtil.checkArgument(ua != null, () -> new ParamCheckException("用户未授信"));
        creditApplyRequest.setUid(ua.getUid());
        if (BooleanUtils.isTrue(htjrBeforeLendSubmitService.needUpdateIdCardEndDate(ua.getUid()))) {
            // 补充活体照片
            htjrCreditApplyConvertService.enhanceFaceInfo(fileInfos, creditApplyRequest);
            // 补充ocr信息
            htjrCreditApplyConvertService.enhanceIdentificationInfo(fileInfos, creditApplyRequest);
        }

    }

    /**
     * 获取渠道名称
     *
     * @return String 返回渠道名称
     */
    @Override
    public String channel() {
        return SystemConstant.HTJR_ROUTENAME;
    }
}
