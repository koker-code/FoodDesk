# FoodDesk

Sistema de gestion para locales de comida.

## Descripcion

FoodDesk es una aplicacion de escritorio desarrollada en Java que permite administrar clientes, productos y pedidos de un local de comida.

El sistema permite realizar operaciones de registro, consulta, edicion y eliminacion. Tambien permite gestionar pedidos para retiro o despacho, calcular sus valores y consultar su estado.

## Tecnologias utilizadas

- Java 21
- JavaFX
- FXML
- Maven
- MySQL
- Git y GitHub

## Funcionalidades principales

- Gestion de clientes.
- Gestion de productos.
- Registro y administracion de pedidos.
- Pedidos para retiro y despacho.
- Calculo del valor de los pedidos.
- Validacion de datos ingresados.
- Almacenamiento de informacion en MySQL.
- Navegacion entre los modulos mediante pestañas.

## Estructura del proyecto

- `conexion`: contiene la clase encargada de establecer la conexion con MySQL.
- `controller`: controla los eventos y la interaccion entre la interfaz y los datos.
- `dao`: contiene las interfaces y clases que realizan las operaciones con la base de datos.
- `model`: contiene las clases que representan los datos y objetos del sistema.
- `repository`: centraliza las operaciones de acceso a los datos.
- `resources`: contiene los archivos FXML utilizados para construir la interfaz grafica.
- `scripts`: contiene los archivos relacionados con la creacion de la base de datos, si corresponde.

## Base de datos

El sistema utiliza MySQL para almacenar la informacion de clientes, productos y pedidos.

Para utilizar la aplicacion es necesario tener creada la base de datos y configurar los datos de conexion en la clase `ConexionBD`.

## Ejecucion del proyecto

1. Tener instalado Java y Maven.
2. Contar con un servidor MySQL en funcionamiento.
3. Crear la base de datos utilizando el script SQL del proyecto.
4. Revisar la configuracion de conexion en `ConexionBD`.
5. Abrir el proyecto desde IntelliJ IDEA y ejecutar la aplicacion.

## Estado del proyecto

Proyecto academico desarrollado como parte de la asignatura de Programacion Orientada a Objetos.