package cn.sunline.cls.own.service.api.tfd;

import cn.sunline.cls.base.service.api.tfd.ClsBaseTFDService;
import cn.sunline.cls.own.service.api.tfd.proto.TFDDepositReq;
import cn.sunline.cls.own.service.api.tfd.proto.TFDDepositResp;

public interface ClsOwnTFDService extends ClsBaseTFDService {

	public TFDDepositResp tfdDeposit(TFDDepositReq req);
}
