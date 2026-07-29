package cn.caijiajia.fundcore.service.fundcore.file.transfer.impl.custinfo.resolve;

import java.util.Date;
import java.util.List;

/**
 * Created by huangshimin on 2019-11-21.
 */
public interface ICustInfoFileResolveService {

    /**
     * 获取需要生成的客户信息
     *
     * @param execDt
     * @return
     */
    List<String> getCustInfoData(Date execDt);

    /**
     * 根据资金包获取需要生成的客户信息
     *
     * @param execDt
     * @return
     */
    default List<String> getCustInfoDataByAssetId(Date execDt, String assetId) {
        return null;
    }


}
