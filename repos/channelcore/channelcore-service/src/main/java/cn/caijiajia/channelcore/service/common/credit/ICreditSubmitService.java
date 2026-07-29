package cn.caijiajia.channelcore.service.common.credit;

import cn.caijiajia.channelcore.entity.webvo.defaults.credit.CreditApplyRequest;
import cn.caijiajia.channelcore.service.Credit;

/**
 * <strong> 申完执行前策略器 </strong>
 * @author shaowei.duan
 *
 */
public interface ICreditSubmitService extends Credit {
	/**
	 * @return 策略器对应渠道
	 */
    String getCreditChannel();

    /**
     * <strong>策略执行器</strong>
     * ** 进件前执行业务逻辑，比如下载图片
     * ** 
     * @param applyRequest 进件报文
     * @return 策略执行结果
     */
    Boolean beforeCreditSubmit(CreditApplyRequest applyRequest);
    
    /**
     * <strong>提审前下载影像件</strong>
     * ① 方法调用顺序：此方法在一身份证多手机号场景下会在beforeCreditSubmit方法前执行
     * 
     * ② 方法定位：这个方法主要是为了拉取渠道方影像件，有些渠道对下载次数有要求，所以先把影像件下载到OSS桶，
     * 在 beforeCreditSubmit 只要把镜像件上传到影像中心
     * 
     * ③ 一身份证多手机号需求只能实名通过后才能把影响件推送到影像中心
     * @param applyRequest 渠道进件报文
     * @return 执行结果
     */
    default Boolean beforeCreditSubmitDowloadImgagew (CreditApplyRequest applyRequest) {
    	
    	return true ;
    }
}
