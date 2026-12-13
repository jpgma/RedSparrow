uniform mat4 u_Matrix;
uniform float u_Time;
attribute vec3 a_Position;
attribute vec3 a_Color;
attribute vec3 a_DirectionVector;
attribute float a_ParticleStartTime;
varying vec3 v_Color;
varying float v_ElapsedTime;

void main()
{
	v_Color = a_Color;
	v_ElapsedTime = u_Time - a_ParticleStartTime;
	vec3 currentPosition = a_Position + (a_DirectionVector * v_ElapsedTime);
	gl_Position = u_Matrix * vec4(currentPosition, 1.0);
	// Emitted by the newest step, which the display hasn't reached yet
	if (v_ElapsedTime < 0.0) gl_Position = vec4(2.0, 2.0, 2.0, 1.0);
	gl_PointSize = 5.0;
}