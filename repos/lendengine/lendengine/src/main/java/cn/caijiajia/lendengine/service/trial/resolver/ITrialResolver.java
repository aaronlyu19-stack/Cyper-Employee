package cn.caijiajia.lendengine.service.trial.resolver;

import cn.caijiajia.framework.exceptions.CjjServerException;

/**
 * @Auther: houjun
 * @Date: 2018/5/17 16:39
 * @Description:
 */
public interface ITrialResolver {

    TrialOutput trial(TrialInput input) throws CjjServerException;
}
