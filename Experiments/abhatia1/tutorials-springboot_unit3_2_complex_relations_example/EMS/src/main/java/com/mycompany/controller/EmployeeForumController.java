package com.mycompany.controller;

import com.mycompany.model.Company;
import com.mycompany.model.Employee;
import com.mycompany.model.EmployeeForum;
import com.mycompany.repository.CompanyRepository;
import com.mycompany.repository.EmployeeForumRepository;
import com.mycompany.service.EmployeeForumService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;



@RestController
@RequestMapping("/api/v1/company")
public class EmployeeForumController {

    @Autowired
    private EmployeeForumService employeeForumService;

    @Autowired
    private EmployeeForumRepository employeeForumRepository;

    @Autowired
    private CompanyRepository companyRepository;

    @GetMapping(value = "/{c_id}/forums", produces = "application/json")
    List<EmployeeForum> getAllEmployeeForumsForCompany(@PathVariable long c_id){
        return employeeForumService.getAllForumsForCompany(c_id);
    }

    @GetMapping(value = "/{c_id}/employee/{e_id}/forums", produces = "application/json")
    List<EmployeeForum> getAllForumForEmployee(@PathVariable long c_id, @PathVariable long e_id){
        return employeeForumService.getAllForumPerEmployee(c_id, e_id);
    }

    @PostMapping(value = "/{c_id}/forums", consumes = "application/json", produces = "application/json")
    public EmployeeForum createForumForCompany(@PathVariable long c_id, @RequestBody EmployeeForum newForum) {
        // Fetch the company from the database (for association)
        Company company = companyRepository.findById(c_id);

        // Check if the company exists, throw an exception if not
        if (company == null) {
            throw new RuntimeException("Company not found");
        }

        // Initialize the new forum
        EmployeeForum forum = new EmployeeForum();
        forum.setName(newForum.getName());
        forum.setCompany(company);

        // Save and return the forum
        return employeeForumRepository.save(forum);
    }
}
