import java.awt.Graphics;
import java.awt.Graphics2D;

public BackgammonBoard implements Board {
    BufferedImage wood;

    private void loadImages() {
        try {
            wood = ImageIO.read(getClass().getResource("/assets/wood.png"));
        } catch (IOException e) {
            System.out.println("Error loading Images" + e);
            System.exit(1);
        }
    }

    public BackgammonBoard() {
        loadImages();
    }

    private void drawSpike(Graphics2D g, Color color, int position) {
        Path2D path = new GeneralPath();
        Point base = position < 13 ? getCheckerCoord(position,0) : getCheckerCoord(position,-1);
        path.moveTo(base.getX(),base.getY());
        path.lineTo(base.getX()+checkerDiameter,base.getY());
        Point tip = position < 13 ? getCheckerCoord(position,5) : getCheckerCoord(position,4);
        path.lineTo(tip.getX()+(checkerDiameter/2),tip.getY());
        path.lineTo(base.getX(),base.getY());
        path.closePath();
        g.setStroke(new BasicStroke(2));
        g.setColor(color);
        g.fill(path);
    }
    
    public void update(Graphics oldg, int width, int height) {
        Graphics2D g = (Graphics2D) oldg;

        g.drawImage(wood, 0, 0, width, height, null);
        double insetX = (leftMargin*3)/4;
        double insetY = rightMargin/8;
        Shape inset = new RoundRectangle2D.Double(insetX,insetY,getWidth()-insetX*2,getHeight()-insetY*2,insetX/4,insetX/4);
        g.setColor(new Color(0.851f,0.741f,0.502f,0.4f));
        // float scale factor, float offset, RenderingHints hints
        RescaleOp lightener = new RescaleOp(1.3f, 30, null);
        BufferedImage lightWood = lightener.filter(wood,null);
        g.setPaint(new TexturePaint(lightWood,new Rectangle(0,0,1920,1080)));
        g.fill(inset);
        for(int i = 1; i < 25; ++i) {
            Color c = i % 2 == 0 ? new Color(1f,1f,1f,0.5f) : new Color(0f,0f,0f,0.5f);
            drawSpike(g,c,i);
        }
    }
}
