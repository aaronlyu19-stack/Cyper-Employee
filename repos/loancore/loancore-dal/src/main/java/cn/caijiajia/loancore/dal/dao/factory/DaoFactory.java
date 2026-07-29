package cn.caijiajia.loancore.dal.dao.factory;

import cn.caijiajia.loancore.dal.dao.IBaseDao;
import cn.caijiajia.loancore.common.type.ErrorResponseEnum;
import cn.caijiajia.loancore.function.exception.LoanBizException;
import lombok.Getter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * <pre>
 * 数据存储层工厂类
 * </pre>
 *
 * @author wangtaotao
 * @date 2024/8/4
 */
@Component
public class DaoFactory {

    @Value("${loan.repository.mode:STANDARD}")
    @Getter
    private String repositoryMode;
    @Autowired
    private List<? extends IBaseDao> baseDaoList;

    /**
     * 根据组织和仓库类型获取对应的数据库仓库实例
     *
     * @param tClass 仓库类类型，用于精确匹配和转换结果
     * @param <T>    泛型参数，表示仓库类类型，必须是IBaseRepository的子类
     * @return 返回匹配的数据库仓库实例
     * @throws LoanBizException 如果没有找到匹配的仓库实例，抛出业务异常
     */
    public <T extends IBaseDao> T getDao(Class<T> tClass) {
        return baseDaoList.stream()
                .filter(baseDao -> baseDao.repositoryMode().name().equals(repositoryMode) && tClass.isInstance(baseDao))
                .findFirst()
                .map(tClass::cast)
                .orElseThrow(() -> new LoanBizException(ErrorResponseEnum.REPOSITORY_NULL));
    }

    public static void main(String[] args) {
        DaoFactory repositoryFactory = new DaoFactory();
        final IBaseDao loanRegRepository = repositoryFactory.getDao(IBaseDao.class);
        System.out.println(loanRegRepository);
    }
}
