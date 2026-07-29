package cn.caijiajia.fundcore.service.fundcore.obtaindata.impl;

import com.google.common.collect.Sets;
import org.apache.commons.lang3.StringUtils;

import java.util.Set;

class ArrayVerifierNode implements VerifierNode{
    public Set<VerifierNode> nodes= Sets.newHashSet();


    @Override
    public String verify(Object value) {
        for (VerifierNode node : nodes) {
            String verify = node.verify(value);
            if(StringUtils.isNotBlank(verify)){
                return verify;
            }
        }
        return null;
    }

    public void addNode(VerifierNode verifierNode){
        if(verifierNode==this){
            return;
        }
        nodes.add(verifierNode);
    }
}