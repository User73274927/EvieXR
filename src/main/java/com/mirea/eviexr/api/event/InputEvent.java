package com.mirea.eviexr.api.event;

import com.mirea.eviexr.api.InputFrame;

/**
 * Событие, возникшее при выполнении условия правила.
 *
 * @param ruleId идентификатор правила
 * @param previousFrame предыдущий кадр
 * @param currentFrame кадр, на котором сработало правило
 */
public record InputEvent(String ruleId, InputFrame previousFrame, InputFrame currentFrame) {
}
