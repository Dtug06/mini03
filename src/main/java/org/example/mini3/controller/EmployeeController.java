package org.example.mini3.controller;

import lombok.RequiredArgsConstructor;
import org.example.mini3.entity.Department;
import org.example.mini3.entity.Employee;
import org.example.mini3.repository.DepartmentRepository;
import org.example.mini3.repository.EmployeeRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;

@Controller
@RequiredArgsConstructor
public class EmployeeController {
    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;
//    @GetMapping("/")
//    public String list(Model model){
//        model.addAttribute("employees",employeeRepository.findAll());
//        return "list";
//    }
@GetMapping("/")
public String list(Model model,
                   @RequestParam(defaultValue = "0") int page,
                   @RequestParam(defaultValue = "5") int size) {

    Pageable pageable = PageRequest.of(page, size);

    Page<Employee> employeePage = employeeRepository.findAll(pageable);

    model.addAttribute("employees", employeePage.getContent());
    model.addAttribute("currentPage", page);
    model.addAttribute("totalPages", employeePage.getTotalPages());

    return "list";
}
    @GetMapping("/new")
    public String showForm(Model model){
        Employee employee=new Employee();
        employee.setDepartment(new Department());
        model.addAttribute("employee",employee);
        model.addAttribute("departments",departmentRepository.findAll());
        return "form";
    }
    @PostMapping("/new/add")
    public String saveEmployee(@ModelAttribute Employee employee,
                               @RequestParam("file") MultipartFile file){

        try{
            if(!file.isEmpty()){
                String nameFile = System.currentTimeMillis() + "_" + file.getOriginalFilename();

                String path = "uploads/";
                File dir = new File(path);
                if(!dir.exists()){
                    dir.mkdirs();
                }

                file.transferTo(new File(path + nameFile));

                employee.setAvatar(nameFile);
            }
        }catch (Exception e){
            e.printStackTrace();
        }

        employeeRepository.save(employee);
        return "redirect:/";
    }
}
