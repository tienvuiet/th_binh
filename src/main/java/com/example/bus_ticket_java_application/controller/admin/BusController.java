package com.example.bus_ticket_java_application.controller.admin;


import com.example.bus_ticket_java_application.model.dto.BusDTO;
import com.example.bus_ticket_java_application.model.entity.Bus;
import com.example.bus_ticket_java_application.model.entity.Enums;
import com.example.bus_ticket_java_application.service.BusService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/admin/bus")
@RequiredArgsConstructor
public class BusController {
    private final BusService busService;
    @GetMapping("/list")
    public String findAll(
            @PageableDefault(page = 0, size = 4, sort = "id", direction = Sort.Direction.ASC) Pageable pageable,
            @RequestParam(name = "keyword", defaultValue = "") String keyword,
            @RequestParam(name = "type", defaultValue = "") Enums.BusType type,
            Model model
            ){
        Page<Bus> buses = busService.findAll(pageable, keyword, type);
        int pageSize = buses.getSize();
        int totalPage = buses.getTotalPages();
        int current = buses.getNumber();
        List<Bus> list =  buses.getContent();
        model.addAttribute("pageSize", pageSize);
        model.addAttribute("totalPage", totalPage);
        model.addAttribute("current", current);
        model.addAttribute("buses", buses.getContent());
        model.addAttribute("keyword", keyword);
        model.addAttribute("type", type);

        return "admin/bus/list";
    }

    @GetMapping("/create")
    public String createForm(
            Model model
    ){
       model.addAttribute("busDTO", new BusDTO());
       return "admin/bus/create";
    }

    @PostMapping("/create")
    public String create(
            @Valid @ModelAttribute(name = "busDTO") BusDTO busDTO,
            BindingResult result,
            Model model
    ){
        if (busService.existsByLicensePlate(busDTO.getLicensePlate())) {
            result.rejectValue(
                    "licensePlate",
                    "error.busDTO",
                    "Biển số xe đã tồn tại"
            );
        }

        if (result.hasErrors()){
            model.addAttribute("busDTO", busDTO);
            return "admin/bus/create";
        }
        Bus bus = Bus.builder()
                .licensePlate(busDTO.getLicensePlate())
                .type(busDTO.getType())
                .totalSeats(busDTO.getTotalSeats())
                .companyName(busDTO.getCompanyName())
                .driverName(busDTO.getDriverName())
                .build();
        busService.save(bus);
        return "redirect:/admin/bus/list";
    }


    //edit
    @GetMapping("/edit/{id}")
    public String editForm(
            @PathVariable(name = "id") Long editId,
            Model model
    ){
        Bus bus = busService.findById(editId);
        BusDTO busDTO = new BusDTO();
        busDTO.setLicensePlate(bus.getLicensePlate());
        busDTO.setType(bus.getType());
        busDTO.setTotalSeats(bus.getTotalSeats());
        busDTO.setCompanyName(bus.getCompanyName());
        busDTO.setDriverName(bus.getDriverName());
        model.addAttribute("busDTO", busDTO);
        return "admin/bus/edit";
    }

    @PostMapping("/edit/{id}")
    public String edit(
            @PathVariable(name = "id") Long editId,
            @Valid @ModelAttribute(name = "busDTO") BusDTO busDTO,
            BindingResult result,
            Model model
    ){
        Bus oldBus = busService.findById(editId);

        if (oldBus == null) {
            return "redirect:/admin/bus/list";
        }
        if (result.hasErrors()){
            model.addAttribute("busDTO", busDTO);
            return "admin/bus/edit";
        }
        oldBus.setLicensePlate(busDTO.getLicensePlate());
        oldBus.setType(busDTO.getType());
        oldBus.setTotalSeats(busDTO.getTotalSeats());
        oldBus.setCompanyName(busDTO.getCompanyName());
        oldBus.setDriverName(busDTO.getDriverName());

        busService.save(oldBus);
        return "redirect:/admin/bus/list";
    }


    @GetMapping("/delete/{id}")
    public String delete(
            @PathVariable(name = "id") Long deleteID
    ){
        busService.delete(deleteID);
        return "redirect:/admin/bus/list";
    }
}
