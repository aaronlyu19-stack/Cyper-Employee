package cn.caijiajia.loancore.loancorebatch.datamigrate.handle.impl.zhx;

import cn.caijiajia.loancore.dal.dao.IGuaranteeBankInfoDao;
import cn.caijiajia.loancore.dal.dao.domain.DataMigrateDetailDO;
import cn.caijiajia.loancore.dal.dao.domain.GuaranteeBankInfoDO;
import cn.caijiajia.loancore.dal.dao.factory.DaoFactory;
import cn.caijiajia.loancore.dal.dao.impl.zhx.convert.GuaranteeBankInfoConvert;
import cn.caijiajia.loancore.loancorebatch.datamigrate.handle.IDataHandleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Objects;

/**
 * 担保公司信息同步
 *
 * @author zfl
 * @date 2025/5/14 13:41
 */
@Component
public class ZHXGuaranteeBankInfoSync implements IDataHandleService {

    @Autowired
    private DaoFactory daoFactory;

    @Override
    public void handle(DataMigrateDetailDO dataMigrateDetail) {
        String dynamicFields = dataMigrateDetail.getDynamicFields();
        GuaranteeBankInfoDO guaranteeBankInfoDO = transferObj(dynamicFields, GuaranteeBankInfoDO.class);
        IGuaranteeBankInfoDao dao = daoFactory.getDao(IGuaranteeBankInfoDao.class);
        GuaranteeBankInfoDO source = dao
                .findGuaranteeBankInfo(guaranteeBankInfoDO.getBank(), guaranteeBankInfoDO.getAssetId(), guaranteeBankInfoDO.getGuaranteeModel());
        if (Objects.nonNull(source)) {
            guaranteeBankInfoDO.setId(source.getId());
        }
        dao.save(guaranteeBankInfoDO);
    }
}
