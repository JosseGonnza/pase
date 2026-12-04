package io.github.jossegonnza.pase.menu;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/public/restaurants")
public class PublicMenuController {

    private final PublicMenuService menus;

    public PublicMenuController(PublicMenuService menus) {
        this.menus = menus;
    }

    @GetMapping("/{slug}/menu")
    public PublicMenu menu(@PathVariable String slug) {
        return menus.menuOf(slug);
    }
}
