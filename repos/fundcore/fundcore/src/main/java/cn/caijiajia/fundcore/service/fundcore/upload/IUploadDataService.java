package cn.caijiajia.fundcore.service.fundcore.upload;

import cn.caijiajia.bankgateway.common.form.LendForm;
import cn.caijiajia.fundcore.bo.common.CreditApplyResult;
import cn.caijiajia.fundcore.bo.common.FileTransferNode;
import cn.caijiajia.fundcore.bo.common.UploadFaceImageInfoBo;
import com.alibaba.fastjson.JSONObject;

/**
 * Created by huangshimin on 2019-05-22.
 */
public interface IUploadDataService {

    /**
     * 授信申请
     *
     * @param object 上传数据参数
     * @return 授信申请结果
     */
    CreditApplyResult uploadData(LendForm lendForm, JSONObject object, CreditApplyResult creditResult);

    CreditApplyResult uploadData(LendForm lendForm, UploadFaceImageInfoBo uploadFaceImageInfoBo);

}
