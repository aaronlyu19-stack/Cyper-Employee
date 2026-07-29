package cn.caijiajia.lendengine.lendfront.util;

import cn.caijiajia.lendengine.common.bo.LendRouteV2Bo;
import cn.caijiajia.lendengine.common.constant.ErrorRspCode;
import cn.caijiajia.lendengine.common.resp.LendRouteV2Resp;
import cn.caijiajia.lendengine.common.resp.LendengineBaseResp;
import cn.caijiajia.lendengine.lendfront.domain.LendRouteContext;
import cn.caijiajia.mvc.exceptions.CjjClientException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.util.ObjectUtils;

@Slf4j
public class LFRespUtil {

	public static <T extends LendengineBaseResp> T respSuccess(T resp) {
		resp.success();
		return resp;
	}

	public static <T extends LendengineBaseResp> T respFail(Throwable t, Class<T> tClass) {
		try {
			if (t != null) {
				log.info("处理错误：" + t.getCause());
			}
			T baseResp = tClass.newInstance();
			baseResp.fail(t);
			return baseResp;
		} catch (Exception e) {
			throw new CjjClientException(ErrorRspCode.INNER_ERROR.getCode(), t.getMessage());
		}
	}

	/**
	 * @param lendRouteV2Bo
	 * @param context
	 * @param message
	 * @return
	 */
	public static <T extends LendengineBaseResp> T respFail(LendRouteV2Bo lendRouteV2Bo, LendRouteContext context, String message) {
		LendRouteV2Resp resp = context.getLendRouteResp();
		if (!ObjectUtils.isEmpty(resp)) {
			if (resp.getRespCode() == 0) {
				resp.setRespCode(500);
			}
			return (T) resp;
		}
		resp = new LendRouteV2Resp();
		resp.setRespCode(ErrorRspCode.LEND_AUDITING_ERROR.getCode());
		resp.setRespMsg(message);
		return (T) resp;
	}
}
