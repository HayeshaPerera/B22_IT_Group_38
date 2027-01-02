package com.group38.steps.M2_225101X;

import com.group38.api.M2_225101X.CategoryApi;
import com.group38.support.M2_225101X.World;
import io.cucumber.java.en.Given;

/** Preconditions: prepare the data each test case needs (through the API). */
public class DataSteps {
    private final World world;
    private final CategoryApi api = new CategoryApi();

    public DataSteps(World world) {
        this.world = world;
    }

    @Given("the category {string} does not exist")
    public void doesNotExist(String name) {
        api.ensureAbsent(name);
    }

    @Given("the main category {string} exists")
    public void mainExists(String name) {
        world.ids.put(name, api.ensureMain(name));
    }

    @Given("the sub-category {string} exists under {string}")
    public void subExists(String name, String parent) {
        world.ids.put(parent, api.ensureMain(parent));
        world.ids.put(name, api.ensureSub(name, parent));
    }

    @Given("{string} has no sub-categories")
    public void noChildren(String name) {
        api.removeChildren(world.ids.get(name), null);
    }

    @Given("{string} has no sub-category except {string}")
    public void onlyChild(String parent, String child) {
        api.removeChildren(world.ids.get(parent), child);
    }

    @Given("{string} has exactly {int} plants")
    public void plants(String name, int count) {
        api.setPlantCount(world.ids.get(name), count);
    }

    @Given("at least {int} categories exist")
    public void atLeast(int wanted) {
        for (int i = 1; api.count() < wanted; i++) {
            api.ensureMain(String.format("Extra%02d", i));
        }
    }

    @Given("I remember the number of categories")
    public void remember() {
        world.countBefore = api.count();
    }
}
