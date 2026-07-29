package cn.caijiajia.fundcore.bo.common;

import cn.caijiajia.fundcore.domain.StageOrder;
import cn.caijiajia.fundcore.domain.StagePlan;
import com.alibaba.fastjson.JSONObject;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.List;
@Getter
@Setter
@NoArgsConstructor
public class RepayInfoPushBo  extends AbstractCommonInfoPushBo{
    private List<StagePlan> stagePlanList;
    private StageOrder stageOrder;
    private JSONObject extendedDate=new JSONObject();
    private Boolean allRepay;
    private Integer repayAmount;
    private String bank;


    @Override
    public Boolean attch(String key, Object value) {
        if(isSelf(key)){
            return attchSelf(key,value);
        }
        extendedDate.put(key,value);
        return true;
    }

    @Override
    public void unAcctch(String key) {
        if(isSelf(key)){
            unAcctchSelf(key);
        }else {
            extendedDate.remove(key);
        }
    }

    @Override
    public <T> T getAttch(String key, Class <T> req) {
        if(isSelf(key)){
            Object attch = getAttch(key);
            if(req.isAssignableFrom(attch.getClass())){
                return (T)attch;
            }else {
                return null;
            }
        }
        return extendedDate.getObject(key,req);
    }

    @Override
    public Object getAttch(String key) {
        if(isSelf(key)){
           return getAttchSelf(key);
        }
        return extendedDate.get(key);
    }
}
