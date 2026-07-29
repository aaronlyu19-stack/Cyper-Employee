package cn.caijiajia.bizflow.process.mapper;

import cn.caijiajia.bizflow.process.domain.BfFlowInfo;

import java.util.List;
import java.util.Map;

/**
 *
 * @author zengxiaojie
 */
public interface FundCoreBizFlowRestoreMapper {


    List<BfFlowInfo> getBfFlowInfos(Map<String, Object> parameters);

}
