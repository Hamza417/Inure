package app.simple.inure.decorations.transitions.compat;

import android.content.Context;
import android.graphics.Path;
import android.transition.ArcMotion;
import android.transition.ChangeBounds;
import android.transition.ChangeImageTransform;
import android.transition.ChangeTransform;
import android.transition.TransitionSet;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.interpolator.view.animation.LinearOutSlowInInterpolator;

/**
 * Transition that performs almost exactly like {@link android.transition.AutoTransition}, but has an
 * added {@link ChangeImageTransform} to support properly scaling up {@link android.widget.ImageView}.
 */
public class DetailsTransitionArc extends TransitionSet {
    
    private int maximumAngle = 90;
    private int minimumHorizontalAngle = 80;
    private int minimumVerticalAngle = 15;
    private long duration = 500L;
    
    public DetailsTransitionArc() {
        init();
    }
    
    public DetailsTransitionArc(int maximumAngle, int minimumHorizontalAngle, int minimumVerticalAngle) {
        this.maximumAngle = maximumAngle;
        this.minimumHorizontalAngle = minimumHorizontalAngle;
        this.minimumVerticalAngle = minimumVerticalAngle;
        init();
    }
    
    /**
     * This constructor allows the transition duration to be
     * set dynamically given the distance that view has to travel
     *
     * @param duration duration of the transition
     */
    public DetailsTransitionArc(long duration) {
        this.duration = duration;
        init();
    }
    
    /**
     * This constructor allows us to use this transition in XML
     */
    public DetailsTransitionArc(Context context, AttributeSet attrs) {
        super(context, attrs);
        init();
    }
    
    private void init() {
        /*
         * Arc motion will set a curve on the objects's
         * motion when the view is transitioning.
         */
        ArcMotion arcMotion = createArcMotion();
        
        /*
         * Makes sure things go smoothly
         */
        setOrdering(ORDERING_TOGETHER);
        
        /*
         * Setting duration to 750L will force the
         * transition to finish last and not interfere
         * with the other transitions that are going on
         * like RecyclerView's layout transition
         * and AndroidX fragment transitions
         */
        addTransition(new ChangeBounds())
                .addTransition(new ChangeTransform())
                .addTransition(new ChangeImageTransform())
                .setDuration(duration)
                .setInterpolator(new LinearOutSlowInInterpolator())
                .setPathMotion(arcMotion);
    }
    
    @NonNull
    private ArcMotion createArcMotion() {
        ArcMotion arcMotion = new ArcMotion() {
            @NonNull
            @Override
            public Path getPath(float startX, float startY, float endX, float endY) {
                if (startX == endX && startY == endY) {
                    Path path = new Path();
                    path.moveTo(startX, startY);
                    path.lineTo(startX, startY + 0.01f);
                    return path;
                }
                return super.getPath(startX, startY, endX, endY);
            }
        };
        
        arcMotion.setMaximumAngle(maximumAngle);
        arcMotion.setMinimumHorizontalAngle(minimumHorizontalAngle);
        arcMotion.setMinimumVerticalAngle(minimumVerticalAngle);
        
        return arcMotion;
    }
}
