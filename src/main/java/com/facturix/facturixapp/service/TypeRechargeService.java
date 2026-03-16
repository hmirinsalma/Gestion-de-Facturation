package com.facturix.facturixapp.service;

import com.facturix.facturixapp.dao.TypeRechargeDAO;
import com.facturix.facturixapp.model.TypeRecharge;
import java.util.List;


public class TypeRechargeService {
    
    private TypeRechargeDAO dao;
    
    public TypeRechargeService() {
        this.dao = new TypeRechargeDAO();
    }
    
   
    public List<TypeRecharge> getTousLesTypesRecharge() {
        return dao.getTousLesTypes();
    }
}