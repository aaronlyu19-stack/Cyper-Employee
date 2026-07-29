package cn.caijiajia.channelcore.service.defaults;

import cn.caijiajia.channelcore.dal.mybatis.model.UserApply;


/**
 * <pre>
 * 用户进件记录相关服务
 * </pre>
 *
 * @author wangtaotao
 * @date 2023/5/11
 */
public interface IUserApplyService {

    /**
     * 校验授信是否重资产额度过期
     *
     * @param userApply
     * @return
     */
    boolean checkUserApplyAssetAccountExpired(UserApply userApply);
    /**
     * 校验授信是否授信拒绝
     *
     * @param userApply
     * @return
     */
    boolean checkUserApplyDenied(UserApply userApply);

}
