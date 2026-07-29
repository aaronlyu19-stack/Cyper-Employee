package cn.caijiajia.payment.innercommon.httpclientadapter.jobpath;

import cn.caijiajia.payment.innercommon.httpclientadapter.path.PayChannelEgressConstants;
import cn.caijiajia.payment.innercommon.httpclientadapter.path.PayChannelInnerPathConstants;

import static cn.caijiajia.payment.innercommon.util.LitePathUtils.urlJoint;

/**
 * @author liMingLiang
 * @date 2019/10/31
 */
public class JobPayChannelPathUtils {

    private JobPayChannelPathUtils() {
    }

    public static String jdPayRecon() {
        return urlJoint(JobPayChannelEgressConstants.JDPAY_RECON, JobPayChannelInnerPathConstants.PATH_JDPAY_RECON);
    }

    public static String baoFooPayRecon() {
        return urlJoint(PayChannelEgressConstants.BAOFOOPAY, JobPayChannelInnerPathConstants.PATH_BAOFOOPAY_RECON_DOWNLOAD);
    }

    public static String wechatPayRecon() {
        return urlJoint(PayChannelEgressConstants.WECHAT, JobPayChannelInnerPathConstants.PATH_WECHATPAY_RECON_DOWNLOAD);
    }

    public static String allInPayUserPayRecon() {
        return urlJoint(PayChannelEgressConstants.ALLINPAY, PayChannelInnerPathConstants.PATH_ALLINPAY_USER_PAY);
    }

}
