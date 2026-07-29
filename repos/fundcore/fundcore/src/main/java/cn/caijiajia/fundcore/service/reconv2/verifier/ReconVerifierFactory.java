package cn.caijiajia.fundcore.service.reconv2.verifier;

import cn.caijiajia.fundrecon.bo.reconv2.FileReconContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Comparator;
import java.util.List;

@Component
public class ReconVerifierFactory {
    @Autowired
    private List<IReconVerifier> reconVerifiers;

    public IReconVerifier findVerifier(FileReconContext context) {
        return reconVerifiers.stream()
                .sorted(Comparator.comparingInt(IReconVerifier::orderBy))
                .filter(porter -> porter.support(context))
                .findFirst()
                .orElseThrow(() -> new RuntimeException("获取不到对应对账文件的verifier"));
    }
}
