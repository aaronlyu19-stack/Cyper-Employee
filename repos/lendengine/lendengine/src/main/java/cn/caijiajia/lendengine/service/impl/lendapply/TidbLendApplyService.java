package cn.caijiajia.lendengine.service.impl.lendapply;

import cn.caijiajia.lendengine.domain.TLendApply;
import cn.caijiajia.lendengine.domain.TLendApplyExample;
import cn.caijiajia.lendengine.mapper.TLendApplyMapper;
import cn.caijiajia.lendengine.tidbmapper.TidbTLendApplyMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * tidb借款申请表查询服务
 *
 * @author 张能华
 * @date 2025/8/5 20:07
 */
@Slf4j
@Service
public class TidbLendApplyService {

    @Autowired
    private TidbTLendApplyMapper tidbTLendApplyMapper;

    @Autowired
    private TLendApplyMapper lendApplyMapper;

    /**
     * 查询借款申请数据
     *
     * @param example 查询条件
     * @param coldBackupQuery 是否查询tidb数据
     * @return 借款申请返回数据
     **/
    public List<TLendApply> queryLendApply(TLendApplyExample example, boolean coldBackupQuery) {
        if (coldBackupQuery){
            return tidbTLendApplyMapper.selectByExample(example);
        }else {
            return lendApplyMapper.selectByExample(example);
        }

    }
}
