package cn.caijiajia.fundcore.service.fundcore.infopush;

import cn.caijiajia.fundcore.bo.common.CommonInfoPushBo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.ResolvableType;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.List;
import java.util.stream.Collectors;
@Service
public class SequencePushService implements SerialInpushGenerator {
    private List<SequencePushHolder> sequencePushHolders;
    @Override
    public String generate(CommonInfoPushBo commonInfoPushBo) {
        for (SequencePushHolder sequencePushHolder : sequencePushHolders) {
            if(sequencePushHolder.resolvableType.isInstance(commonInfoPushBo)){
                return sequencePushHolder.serialInpushGenerator.generate(commonInfoPushBo);
            }
        }
        return null;
    }

    @Autowired
    public void init(List<SerialInpushGenerator> serialInpushGeneratorList){
        sequencePushHolders=serialInpushGeneratorList.stream().filter(value->value!=this).map(SequencePushHolder::holder).collect(Collectors.toList());

    }


    private static class SequencePushHolder{
        private ResolvableType resolvableType;
        private SerialInpushGenerator serialInpushGenerator;

        public SequencePushHolder(ResolvableType resolvableType,SerialInpushGenerator serialInpushGenerator){
            this.resolvableType=resolvableType;
            this.serialInpushGenerator=serialInpushGenerator;
        }

        public static SequencePushHolder holder(SerialInpushGenerator serialInpushGenerator){
            ResolvableType resolvableType=ResolvableType.forType(serialInpushGenerator.getClass()).as(SerialInpushGenerator.class).getGeneric(0);
            return new SequencePushHolder(resolvableType,serialInpushGenerator);
        }
    }
}
