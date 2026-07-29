package cn.caijiajia.fundcore.service.fundcore.common.factory;

import cn.caijiajia.fundcore.service.fundcore.common.impl.OperatorDataBaseAdapter;
import cn.caijiajia.fundcore.service.fundcore.common.inter.IOperatorDataBase;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class OperatorDataBaseFactory {

    @Autowired
    private OperatorDataBaseAdapter operatorDataBaseAdapter;

    private final static Map<String, IOperatorDataBase> operatorDataBaseMap = new ConcurrentHashMap<>();

    public OperatorDataBaseFactory(List<IOperatorDataBase> operatorDataBaseList){
        operatorDataBaseList.stream().forEach(service -> operatorDataBaseMap.putIfAbsent(service.getBank(), service));
    }

    public IOperatorDataBase findConcreteService(String bank) {
        return operatorDataBaseMap.getOrDefault(bank, operatorDataBaseAdapter);
    }
}
