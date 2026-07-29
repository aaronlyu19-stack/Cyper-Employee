package cn.caijiajia.channelcore.difference.skzx.service.lend;

import cn.caijiajia.channelcore.difference.skzx.constants.SkzxConstants;
import cn.caijiajia.channelcore.difference.skzx.constants.credit.QficoAssessResult;
import cn.caijiajia.channelcore.difference.skzx.entity.notify.SkzxQficoQueryResponse;
import cn.caijiajia.channelcore.difference.skzx.entity.webvo.lend.SkzxLendSubmitRequest;
import cn.caijiajia.channelcore.difference.skzx.service.credit.SkzxQficoService;
import cn.caijiajia.channelcore.enums.SystemChannel;
import cn.caijiajia.channelcore.service.bo.lend.LendParams;
import cn.caijiajia.channelcore.service.common.credit.IBeforeLendSubmitService;
import cn.hutool.json.JSONUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <pre>
 * 360数科智信借款提交前置
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/3/30
 */
@Service
public class SkzxBeforeLendSubmitServiceImpl implements IBeforeLendSubmitService {

    @Autowired
    private SkzxQficoService qficoService;

    @Override
    public String getCreditChannel() {
        return SystemChannel.SKZX.getChannel();
    }

    @Override
    public Boolean beforeLendSubmit(LendParams lendParams) {
        final String extInfo = lendParams.getExtInfo();
        if (StringUtils.isNotBlank(extInfo)) {
            final JSONObject extInfoJson = JSON.parseObject(extInfo);
            final String assessResult = extInfoJson.getString(SkzxConstants.API_APPEN_AUDIT_SKZX_QFICO_LEND_APPLY_RESULT);
            final String qficoApplyNo = extInfoJson.getString(SkzxConstants.API_APPEN_AUDIT_SKZX_QFICO_LEND_APPLY_NO);
            if (QficoAssessResult.P.name().equals(assessResult) && StringUtils.isNotBlank(qficoApplyNo)) {
                SkzxLendSubmitRequest request = JSONObject.parseObject(extInfo, SkzxLendSubmitRequest.class);
                if (request != null && request.getBankCardInfo() != null) {
                    final SkzxQficoQueryResponse skzxQficoQueryResponse = qficoService.qficoLendResult(qficoApplyNo, request.getBankCardInfo());
                    extInfoJson.put(SkzxConstants.API_APPEN_AUDIT_SKZX_QFICO_LEND_QUERY_RESULT, JSONUtil.toJsonStr(skzxQficoQueryResponse));
                    lendParams.setExtInfo(extInfoJson.toJSONString());
                }
            }
        }
        return true;
    }
}
