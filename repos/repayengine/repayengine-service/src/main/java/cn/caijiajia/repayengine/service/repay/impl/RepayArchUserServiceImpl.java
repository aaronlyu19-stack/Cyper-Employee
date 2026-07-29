package cn.caijiajia.repayengine.service.repay.impl;

import cn.caijiajia.repayengine.repository.dto.TRepayArchUser;
import cn.caijiajia.repayengine.repository.dto.TRepayArchUserExample;
import cn.caijiajia.repayengine.repository.mapper.TRepayArchUserMapper;
import cn.caijiajia.repayengine.service.repay.IRepayArchUserService;
import cn.caijiajia.repayengine.service.repay.bo.repayapply.RepayArchUser;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.CollectionUtils;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * @description:
 * @author: wuqingwu
 * @create: 2023/07/19 13:48
 */
@Service
@Slf4j
public class RepayArchUserServiceImpl implements IRepayArchUserService {

    @Autowired
    private TRepayArchUserMapper repayArchUserMapper;
    @Autowired
    private ModelMapper modelMapper;


    @Override
    public RepayArchUser queryByUid(String uid) {
        TRepayArchUserExample example = new TRepayArchUserExample();
        example.createCriteria().andUidEqualTo(uid);
        List<TRepayArchUser> repayArchUserList = repayArchUserMapper.selectByExample(example);
        if(CollectionUtils.isNotEmpty(repayArchUserList)){
            RepayArchUser repayArchUser = new RepayArchUser();
            modelMapper.map(repayArchUserList.get(0), repayArchUser);
            return repayArchUser;
        }
        return null;
    }
}
