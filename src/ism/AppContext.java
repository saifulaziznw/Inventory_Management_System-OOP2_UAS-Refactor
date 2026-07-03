/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package ism;

import ism.controller.AuthController;
import ism.controller.BillingController;
import ism.controller.InventoryController;

/**
 *
 * @author ipalr
 */
public class AppContext {
    public static AuthController      authController;
    public static InventoryController inventoryController;
    public static BillingController   billingController;
}
