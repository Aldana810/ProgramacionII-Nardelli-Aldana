#include <stdio.h>

int main()
{
char nombre;
int edad;
float altura;
 
printf ("ingrese Inicial de nombre\n");
scanf (" %c",&nombre);
printf ("ingrese edad\n");
scanf ("%d",&edad);
printf ("ingrese su altura en metros\n");
scanf ("%f",&altura);	

printf("Incial del nombre: %c\n",nombre);
printf("Edad: %d\n", edad);
printf("Altura: %.2f\n",altura);
	return 0;
}
