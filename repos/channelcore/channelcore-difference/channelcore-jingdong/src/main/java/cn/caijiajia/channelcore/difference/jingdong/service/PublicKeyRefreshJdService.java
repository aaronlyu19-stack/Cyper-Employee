package cn.caijiajia.channelcore.difference.jingdong.service;

import cn.caijiajia.channelcore.difference.jingdong.config.CRPLSecurityManager;
import cn.caijiajia.channelcore.difference.jingdong.config.CRPLSecurityManagerV2;
import cn.caijiajia.channelcore.difference.jingdong.constants.JingdongSystemConstant;
import cn.caijiajia.channelcore.difference.jingdong.entity.JingdongSysInfo;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.JingdongResponseBody;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.safety.JingdongPublicKeyRequest;
import cn.caijiajia.channelcore.difference.jingdong.entity.webvo.safety.JingdongPublicKeyResponse;
import cn.caijiajia.channelcore.difference.jingdong.enums.RespJingdongSysCode;
import cn.caijiajia.channelcore.module.remoting.utilities.HttpReqContextLocal;
import cn.caijiajia.channelcore.module.remoting.utilities.RestFulHandlerConstantInfo;
import cn.caijiajia.channelcore.service.common.CommonService;
import cn.caijiajia.channelcore.service.config.ConfigsUtil;
import com.aliyun.openservices.shade.com.alibaba.fastjson.JSON;
import com.aliyun.openservices.shade.com.alibaba.fastjson.TypeReference;
import org.apache.commons.lang3.BooleanUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.concurrent.atomic.AtomicInteger;

@Service
public class PublicKeyRefreshJdService {
	protected Logger logger = LoggerFactory.getLogger(this.getClass());
    @Resource
    private CommonService commonService;
	@Resource
	private ConfigsUtil configsUtil;
	@Autowired
    private CRPLSecurityManager cRPLSecurityManager;
	@Autowired
	private CRPLSecurityManagerV2 crplSecurityManagerV2;
    ///
	private final AtomicInteger state = new AtomicInteger(ST_NOT_READY);
	/** 就绪状态 **/
    private static final int ST_NOT_READY = 1;
    /** 刷新中 **/
    private static final int ST_STARTED = 2;
	
	public String refreshPulicKey () {
		int s = this.state.get();
		if (s == ST_STARTED) return null; 
		try {
			this.state.set(ST_STARTED);
			HttpReqContextLocal.creation() ;
			HttpReqContextLocal.get().refreshArgument(RestFulHandlerConstantInfo.HANDLER_REQUESTROUTENAME, JingdongSystemConstant.RouteName_Code);
			String crplPublicCert = callJDpubliKey() ;
			if(BooleanUtils.isTrue(configsUtil.jdCertVersionSwitch())){
				crplSecurityManagerV2.setCrplPublicCert(crplPublicCert);
			}else{
				cRPLSecurityManager.setCrplPublicCert(crplPublicCert);
			}
			return crplPublicCert ;
		} catch (Exception e) {
			logger.error("警告,同步京东渠道公钥失败" , e);
			return null;
		} finally {
			HttpReqContextLocal.clear();
			this.state.set(ST_NOT_READY);
		}
	}
	
	private String callJDpubliKey () {
		logger.info("------调用京东公钥接口服务--------");
		JingdongPublicKeyRequest notifyBo = new JingdongPublicKeyRequest();
		String notifOutDto = commonService
				.egressPost(JingdongSystemConstant.RouteName_Code, "getPublicKey", notifyBo, String.class);
		JingdongResponseBody<JingdongPublicKeyResponse> respon = JSON.parseObject(notifOutDto, 
				new TypeReference<JingdongResponseBody<JingdongPublicKeyResponse>>() {});
		JingdongSysInfo sysInfo = respon.getSysInfo();
		if (!sysInfo.getSysCode().equals(RespJingdongSysCode.SUCCESS.getCode())) {
			logger.error("响应报文失败");
			return null ;
		}
		JingdongPublicKeyResponse publicKey = respon.getBizInfo();
		if (!publicKey.getBizCode().equals(RespJingdongSysCode.SUCCESS.getCode())) {
			logger.error("响应报文失败");
			return null ;
		}
		return publicKey.getCert() ;
	}
}
