package multitask2.controller;

import com.github.forax.zen.ApplicationContext;
import com.github.forax.zen.PointerEvent;
import multitask2.view.EndView;

public final class EndController {
    public enum Choice { REPLAY, MENU }
    
    private final ApplicationContext context;
    private final EndView view;
    private Choice choice = null;
    
    public EndController(ApplicationContext context, EndView view) {
        this.context = context;
        this.view = view;
    }
    
    public Choice run() {
        while (choice == null) {
            view.render();
            var event = context.pollEvent();
            if (event instanceof PointerEvent pointerEvent
                    && pointerEvent.action() == PointerEvent.Action.POINTER_DOWN) {
                var location = pointerEvent.location();
                if (view.isReplayButtonAt(location.x(), location.y())) {
                    choice = Choice.REPLAY;
                } else if (view.isMenuButtonAt(location.x(), location.y())) {
                    choice = Choice.MENU;
                }
            }
        }
        return choice;
    }
}