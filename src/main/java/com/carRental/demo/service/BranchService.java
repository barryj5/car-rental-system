package com.carRental.demo.service;

import com.carRental.demo.entity.Branch;
import com.carRental.demo.repository.BranchRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BranchService {
    private final BranchRepository branchRepository;

    public BranchService(BranchRepository branchRepository){
        this.branchRepository = branchRepository;
    }

    public List<Branch> getAllBranches(){
        return branchRepository.findAll();
    }

    public Branch getBranchById(Long id){
        return branchRepository.findById(id).
                orElseThrow(()->new RuntimeException("Branch not found with id " + id));
    }

    public Branch saveBranch(Branch branch){
        String name = branch.getName();
        if(branchRepository.existsByName(name)){
            throw new RuntimeException("Branch already exists");
        }

        return branchRepository.save(branch);
    }

    public void deleteBranch(Long id){
        branchRepository.deleteById(id);
    }

    public List<Branch> getBranchByCity(String city){
        return branchRepository.findByCity(city);
    }

    public Branch updateBranch(Long id,Branch branch){
        Branch existing = getBranchById(id);

        if(!(branch.getName().equals(existing.getName()))){
            if(branchRepository.existsByName(branch.getName())){
                throw new RuntimeException("Branch already exists");
            }
        }

        existing.setName(branch.getName());
        existing.setCity(branch.getCity());
        existing.setAddress(branch.getAddress());
        existing.setPhone(branch.getPhone());

        return branchRepository.save(existing);
    }
}
