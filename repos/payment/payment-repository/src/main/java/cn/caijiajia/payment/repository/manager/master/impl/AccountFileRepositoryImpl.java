package cn.caijiajia.payment.repository.manager.master.impl;

import cn.caijiajia.payment.common.constant.inner.PaymentConstants;
import cn.caijiajia.payment.common.enums.AccountFileType;
import cn.caijiajia.payment.domain.dto.account.AccountFileDo;
import cn.caijiajia.payment.repository.dto.TAccountFile;
import cn.caijiajia.payment.repository.dto.TAccountFileExample;
import cn.caijiajia.payment.repository.dto.converter.AccountMapping;
import cn.caijiajia.payment.repository.manager.master.IAccountFileRepository;
import cn.caijiajia.payment.repository.master.TAccountFileMapper;
import org.apache.commons.collections4.CollectionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 账户文件
 *
 * @author: wuqingwu
 * @create: 2025/05/07 19:52
 */
@Repository
public class AccountFileRepositoryImpl implements IAccountFileRepository {

    @Autowired
    private TAccountFileMapper accountFileMapper;

    @Override
    public int insertSelective(AccountFileDo accountFileDo) {
        TAccountFile tAccountFile = AccountMapping.INSTANCE.convertTAccountFile(accountFileDo);
        return accountFileMapper.insertSelective(tAccountFile);
    }

    @Override
    public List<AccountFileDo> queryByAccountIdAndType(String accountId, List<AccountFileType> accountFileTypes) {
        TAccountFileExample example = new TAccountFileExample();
        TAccountFileExample.Criteria criteria = example.createCriteria().andAccountIdEqualTo(accountId);
        if(CollectionUtils.isNotEmpty(accountFileTypes)){
            criteria.andFileTypeIn(accountFileTypes.stream().map(Enum::name).collect(Collectors.toList()));
        }
        List<TAccountFile> tAccountFiles = accountFileMapper.selectByExampleWithBLOBs(example);
        if(CollectionUtils.isEmpty(tAccountFiles)){
            return null;
        }
        return AccountMapping.INSTANCE.convertAccountDetailDoList(tAccountFiles);
    }

    @Override
    public int updFileByFileNo(AccountFileDo accountFileDo) {
        TAccountFile tAccountFile = AccountMapping.INSTANCE.convertTAccountFile(accountFileDo);
        TAccountFileExample example = new TAccountFileExample();
        example.createCriteria().andFileNoEqualTo(accountFileDo.getFileNo());

        tAccountFile.setFileNo(null);
        return accountFileMapper.updateByExampleSelective(tAccountFile,example);
    }

    @Override
    @Transactional(rollbackFor = RuntimeException.class, transactionManager = PaymentConstants.TRANSACTION_MANAGER_PAYMENT)
    public int updFilesByFileNo(List<AccountFileDo> updAccountFileDos) {
        return updAccountFileDos.stream().map(this::updFileByFileNo).mapToInt(n -> n).sum();
    }
}
