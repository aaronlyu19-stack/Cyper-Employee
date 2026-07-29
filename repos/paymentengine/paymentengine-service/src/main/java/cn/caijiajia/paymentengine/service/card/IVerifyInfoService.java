package cn.caijiajia.paymentengine.service.card;


import cn.caijiajia.paymentengine.domain.bo.card.VerifyInfo;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2021/12/03 10:41
 */
public interface IVerifyInfoService {

    boolean insert(VerifyInfo verifyInfo);

    VerifyInfo getByVerifySerial(String verifySerial);

    boolean updateByVerifySerial(VerifyInfo verifyInfo);

    VerifyInfo getByTransSerial(String transSerial);

    VerifyInfo getByUidAndVerifyToken(String uid, String channelSerial);
}
