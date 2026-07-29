package cn.sunline.service.mock.req;

import cn.sunline.cls.base.service.api.tfd.proto.TFDSetupWithdrawReq;
import cn.sunline.service.mock.BaseMock;
import com.google.gson.Gson;
import org.springframework.core.io.Resource;

/**
 * <pre>
 *
 * </pre>
 * Created by wangtaotao on 2021/1/7.
 */
public class ReqMock extends BaseMock {

    private final static ReqMock INSTANCE = new ReqMock();

    private ReqMock(){}

    public static ReqMock getInstance(){
        return INSTANCE;
    }


    public TFDSetupWithdrawReq mockTFDSetupWithdrawReq(Resource data){
        String json = super.getData(data);
        return new Gson().fromJson(json, TFDSetupWithdrawReq.class);
    }
}
