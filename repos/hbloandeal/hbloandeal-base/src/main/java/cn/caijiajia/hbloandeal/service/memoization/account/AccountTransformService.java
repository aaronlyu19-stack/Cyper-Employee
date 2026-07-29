package cn.caijiajia.hbloandeal.service.memoization.account;

import cn.caijiajia.hbloandeal.bo.Account;
import cn.caijiajia.loan.common.resp.account.AccountResp;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;

/**
 * Created by Terry on 2019/4/19.
 */
@Service
public class AccountTransformService {

    public List<Map> transformToAccountMapList(List<AccountResp> accountRespList) {
        return JSONArray.parseArray(JSONArray.toJSONString(accountRespList), Map.class);
    }

    public List<Account> transformAccountObjList(List<AccountResp> accountRespList) {
        return JSONArray.parseArray(JSONArray.toJSONString(accountRespList), Account.class);
    }

    public Account transformAccountObj(AccountResp accountResp) {
        return JSONObject.parseObject(JSONObject.toJSONString(accountResp), Account.class);
    }
}
