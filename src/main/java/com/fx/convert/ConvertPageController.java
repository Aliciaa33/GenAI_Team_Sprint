package com.fx.convert;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/** Serves the calculator at the requirement's /convert URL. */
@Controller
public class ConvertPageController {

    @GetMapping("/convert")
    public String page() {
        return "forward:/convert.html";
    }
}
