package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ResolvableType;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class BeanPreInfoPushFactory implements PreInfoPushFactory {
    private List<PreInfoPushHolder> preInfoPushHolderList;

    @Override
    public PreInfoPush getPreInfoPush(CommonInfoPushBo commonInfoPushBo) {
        for (PreInfoPushHolder preInfoPushHolder : preInfoPushHolderList) {
            if(preInfoPushHolder.resolvableType.isInstance(commonInfoPushBo)){
                return preInfoPushHolder.preInfoPush;
            }
        }
        return null;
    }
    @Autowired
    public void setPreInfoPushs(List<PreInfoPush> preInfoPushs){
        preInfoPushHolderList=preInfoPushs.stream().map(PreInfoPushHolder::holder).collect(Collectors.toList());
    }

    private static class PreInfoPushHolder{
        private ResolvableType resolvableType;
        private PreInfoPush preInfoPush;

        public PreInfoPushHolder(ResolvableType resolvableType,PreInfoPush preInfoPush){
            this.resolvableType=resolvableType;
            this.preInfoPush=preInfoPush;
        }

       public static PreInfoPushHolder holder(PreInfoPush preInfoPush){
            ResolvableType resolvableType=ResolvableType.forType(preInfoPush.getClass()).as(PreInfoPush.class).getGeneric(0);
            return new PreInfoPushHolder(resolvableType,preInfoPush);
        }
    }
}
