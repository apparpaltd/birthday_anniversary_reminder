package com.apparpaltd.abhishek.birthdayanniversaryreminder;

import org.junit.Test;
import static org.junit.Assert.*;

import android.R;

public class MenuItemDtoTest {

    @Test
    public void testMenuItemDto() {
        MenuItemDto item = new MenuItemDto(R.drawable.ic_menu_add, "Add Event");
        assertEquals(R.drawable.ic_menu_add, item.getIcon());
        assertEquals("Add Event", item.getTitle());

        item.setTitle("Settings");
        item.setIcon(R.drawable.ic_menu_preferences);
        assertEquals("Settings", item.getTitle());
        assertEquals(R.drawable.ic_menu_preferences, item.getIcon());
    }
}
