package multitask2.view.games;

import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.Objects;

import multitask2.model.games.Fly;

public class FlyView implements GameView {
	private final Fly fly;
	
	public FlyView(Fly fly) {
      this.fly = Objects.requireNonNull(fly);
      super();
	}
	
	@Override
	public void render(Graphics2D graphics, Rectangle area) {
		// TODO Auto-generated method stub
		GameView.checkInput(graphics, fly, area);
	}

}
