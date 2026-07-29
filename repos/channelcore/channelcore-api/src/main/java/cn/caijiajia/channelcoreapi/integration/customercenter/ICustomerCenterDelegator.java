package cn.caijiajia.channelcoreapi.integration.customercenter;

import cn.caijiajia.channelcoreapi.constants.Indicator;
import cn.caijiajia.channelcoreapi.constants.customer.HashType;
import cn.caijiajia.channelcoreapi.domain.card.CardBO;
import cn.caijiajia.channelcoreapi.domain.customer.CustomerHashBO;
import cn.caijiajia.channelcoreapi.domain.customer.CustomerMainBO;
import cn.caijiajia.channelcoreapi.domain.user.UserCloseCheckInfoBo;
import cn.caijiajia.channelcoreapi.integration.IDelegator;

import java.util.ArrayList;
import java.util.List;

/**
 * <pre>
 * 调用客户中心应用相关接口委托类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/12/25
 */
public interface ICustomerCenterDelegator extends IDelegator {

    /**
     * 查询客户信息
     *
     * @param md5  md5
     * @param type md5类型
     * @return UserHashBO
     */
    CustomerHashBO getUserHashByMd5(String md5, HashType type);

    /**
     * 查询客户信息
     * 支持是否强制从Hb查询
     *
     * @param md5    md5
     * @param type   md5类型
     * @param fromHb 是否强制从Hb查询
     * @return UserHashBO
     */
    CustomerHashBO getUserHashByMd5(String md5, HashType type, Indicator fromHb);

    /**
     * 查询客户信息
     *
     * @param uid 用户id
     * @return CustomerMainBO
     */
    CustomerMainBO queryMainInfo(String uid);

    /**
     * <strong>查询客户信息</strong>
     *
     * @param idNo 身份证号
     * @return 实名信息
     */
    CustomerMainBO queryCustomerMainByIdNo(String idNo);

    /**
     * 批量查询客户信息
     *
     * @param idNoList 身份证号码列表
     * @return 实名信息列表
     */
    default List<CustomerMainBO> queryCustomerMainByIdNos(List<String> idNoList) {
        return new ArrayList<>();
    }

    /**
     * 根据uid查询卡信息
     *
     * @param channel 渠道
     * @param uid     内部用户id
     * @return List<CardBO>
     */
    List<CardBO> getCardInfoList(String channel, String uid);

    /**
     * 根据卡号查询银行卡信息
     *
     * @param cardNo 卡号
     * @return 银行卡对象
     */
    CardBO getCardInfoByCardNo(String cardNo);

    /**
     * <strong>放款卡保存</strong>
     * @param cardBO
     * @return
     */
    CardBO pushCard(CardBO cardBO);

    /**
     * <strong>用户注销</strong>
     * @param uid 用户id
     * @return 用户注销信息
     */
    UserCloseCheckInfoBo checkCloseUser(String uid);

    /**
     * <strong>用户注销</strong>
     * @param uid 用户id
     */
    void closeUser(String uid);
}
