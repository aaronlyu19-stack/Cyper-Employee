package cn.caijiajia.fundcore.service.gateway.fundgw.callback;

import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.multidb.threadlocal.DbKeyThreadlocalStore;
import cn.caijiajia.fundcore.service.fundcore.common.StageOrderService;
import cn.caijiajia.fundcore.service.fundcore.order.impl.CommonOrderQueryService;
import cn.caijiajia.fundcore.service.fundcore.upload.impl.UploadDataService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.ObtainImageInfoService;
import cn.caijiajia.fundcore.service.gateway.obtaindata.image.resp.ImageInfoResp;
import cn.caijiajia.fundgwcommon.base.GateWayMessageRequest;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections.CollectionUtils;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.util.Base64Utils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * @author 胡彪
 * @date 2019-10-25
 */
@Slf4j
@Component
@Order(value = Ordered.HIGHEST_PRECEDENCE)
public class MiBankFileQueryCallbackServiceImpl implements FundGatewayCallbackService {

    private static final String INTERFACE_ID = "mibank.fileQuery.callback.interface";
    private static final List<String> DEFAULT_HANDLE_METHOD = Arrays.asList("user.credit.notify", "mi.pay.result.notify");
    private static final String FILE_QUERY_METHOD = "plat.query.file";
    private static final String REPAY_NOTICE_METHOD = "mi.repay.result.notify";

    @Autowired
    private ObtainImageInfoService obtainImageInfoService;

    @Autowired
    private UploadDataService uploadDataService;

    @Autowired
    private CommonOrderQueryService commonOrderQueryService;

    @Autowired
    private StageOrderService stageOrderService;


    @Override
    public String handle(GateWayMessageRequest request, Map<String, String> headerMap) {
        JSONObject req = JSONObject.parseObject(request.getMessageBody());

        String method = req.getString("method");

        if (FILE_QUERY_METHOD.equals(method)) {
            //文件查询回调
            return queryFile(request, req);
        }

        if (REPAY_NOTICE_METHOD.equals(method)) {
            //还款通知
            return repayNotice(request, req);
        }

        return buildResponse(0, "成功", null);


    }


    @Override
    public boolean canHandle(GateWayMessageRequest request) {
        return INTERFACE_ID.equals(request.getInterfaceId());
    }


    private String getPath(Integer fileType, ImageInfoResp imageInfoResp) {
        if (1 == fileType) {
            return imageInfoResp.getIdCardBo().getIdCardFont();
        } else if (2 == fileType) {
            return imageInfoResp.getIdCardBo().getIdCardBack();
        } else {
            List<String> livePhotos = imageInfoResp.getLivePhotos();
            if (CollectionUtils.isEmpty(livePhotos)) {
                return null;
            }
            return livePhotos.get(0);
        }
    }


    private String queryFile(GateWayMessageRequest request, JSONObject req) {
        if (StringUtils.isEmpty(req.getString("openId"))) {
            return buildResponse(10002, "用户标识为空", null);
        }
        if (req.getInteger("type") == null) {
            return buildResponse(10002, "文件类型为空", null);
        }

        try {
            ImageInfoResp imageInfo = obtainImageInfoService.getImageInfo(req.getString("openId"));
            String filePath = getPath(req.getInteger("type"), imageInfo);
            if (StringUtils.isEmpty(filePath)) {
                return buildResponse(90000, "用户该类型文件缺失", null);
            }
            byte[] fileContent = uploadDataService.getFileContent(imageInfo.getBucketName(), filePath);
            return buildResponse(0, "成功", Base64Utils.encodeToString(fileContent));
        } catch (Exception e) {
            log.warn("小米{}接口获取影像文件失败", request.getInterfaceId(), e);
        }
        return buildResponse(90000, "用户该类型文件缺失", null);
    }


    private String repayNotice(GateWayMessageRequest request, JSONObject req) {

        //非成功的无需处理
        if (req.getIntValue("repayStatus") != 3) {
            return buildResponse(0, "成功", null);
        }

        // 1表示用户主动还款，这里无需处理
        if (req.getIntValue("tradeType") == 1) {
            return buildResponse(0, "成功", null);
        }

        DbKeyThreadlocalStore.setBankThreadLocal("MIBANK");
        JSONArray contractList = req.getJSONArray("contractList");
        contractList.forEach(contract -> {
            String loanNo = ((JSONObject) contract).getString("contractNo");
            //触发更新核心及我方分期状态
            StageOrder order = stageOrderService.getStageOrderLoanReceiptNo(loanNo);
            if (order != null) {
                commonOrderQueryService.syncLoanStage(order, true);
            } else {
                log.info("小米批扣还款通知的订单不存在,loanNo={}", loanNo);
            }

        });

        return buildResponse(0, "成功", null);
    }


    private String buildResponse(Integer code, String msg, String data) {
        JSONObject object = new JSONObject();
        object.put("code", code);
        object.put("msg", msg);
        object.put("data", data);
        return object.toJSONString();
    }
}
