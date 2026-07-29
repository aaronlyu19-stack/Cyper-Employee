package cn.caijiajia.fundcore.service.fundcore;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.framework.exceptions.CjjClientException;
import cn.caijiajia.fundcore.bo.account.PreAccountResult;
import cn.caijiajia.fundcore.domain.Bank2Account;
import cn.caijiajia.fundcore.domain.Bank2AccountExample;
import cn.caijiajia.fundcore.mapper.Bank2AccountMapper;
import cn.caijiajia.fundcore.util.CopyObjectUtils;
import cn.caijiajia.loan.feignclient.util.CjjClientPreconditions;
import org.apache.commons.collections.CollectionUtils;
import org.springframework.beans.BeanWrapperImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.beans.PropertyDescriptor;
import java.util.List;

@Service
public class Bank2AcctService {
    @Autowired
    private Bank2AccountMapper bank2AccountMapper;

    public Bank2Account insertBank2AccountOrUpdate(LendForm lendForm, PreAccountResult preAccountResult){
        Bank2Account bank2AccountByUid = getBank2AccountByUid(lendForm.getUid());
        if(bank2AccountByUid==null){
            bank2AccountByUid=new Bank2Account();
            bank2AccountByUid.setName(lendForm.getCustName());
            bank2AccountByUid.setUid(lendForm.getUid());
            bank2AccountByUid.setIsActive("1");
            updateBank2Account(preAccountResult.getBank2Account(),bank2AccountByUid);
            bank2AccountMapper.insertSelective(bank2AccountByUid);
        }else {
            updateBank2Account(preAccountResult.getBank2Account(),bank2AccountByUid);
            bank2AccountMapper.updateByPrimaryKeySelective(bank2AccountByUid);
        }
        return bank2AccountByUid;

    }

    public void updateBank2Account(Bank2Account source,Bank2Account dest){
        CopyObjectUtils.copy(source,dest);
    }

    private void cleanBank2AccountFiled(Bank2Account bank2Account){
        bank2Account.setCreatedAt(null);
        bank2Account.setUpdatedAt(null);
    }

    public Bank2Account getBank2AccountByUid(String uid){
        CjjClientPreconditions.notBlank(uid);
        Bank2AccountExample bank2AccountExample=new Bank2AccountExample();
        bank2AccountExample.createCriteria().andUidEqualTo(uid);
        List <Bank2Account> bank2Accounts = bank2AccountMapper.selectByExample(bank2AccountExample);
        if(CollectionUtils.isEmpty(bank2Accounts)){
            return null;
        }else {
            return bank2Accounts.get(0);
        }
    }

    public Bank2Account getBank2AccountByUidThrowException(String uid){
        Bank2Account bank2AccountByUid = getBank2AccountByUid(uid);
        if(bank2AccountByUid==null){
            throw new CjjClientException(1001,"uid="+uid+"不存在二类户号");
        }
        return  bank2AccountByUid;
    }


}
