package cn.caijiajia.lendengine.service.trial;

import cn.caijiajia.framework.exceptions.CjjServerException;
import cn.caijiajia.lendengine.service.trial.resolver.TrialInput;
import cn.caijiajia.lendengine.service.trial.resolver.TrialOutput;

/**
 * @Auther: houjun
 * @Date: 2018/5/17 18:08
 * @Description:
 */
public interface ITrialService {

    TrialOutput trial(TrialInput input) throws CjjServerException;
}
