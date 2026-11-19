package com.manuelacastaneda.calculadoranomina.logica

fun calcularNomina(
    salarioBasico: Double,
    horasDiurnas: Double,
    horasNocturnas: Double,
    esDominical: Boolean,
    transporteEmpresa: Boolean
): ResultadoNomina {

    val valorHora = salarioBasico / HORAS_MENSUALES

    val factorDiurno = if (esDominical) FACTOR_DIURNA_DOMINICAL else FACTOR_DIURNA
    val factorNocturno = if (esDominical) FACTOR_NOCTURNA_DOMINICAL else FACTOR_NOCTURNA
    val pagoExtrasDiurnas = horasDiurnas * valorHora * factorDiurno
    val pagoExtrasNocturnas = horasNocturnas * valorHora * factorNocturno
    val totalHorasExtra = pagoExtrasDiurnas + pagoExtrasNocturnas

    val ibc = salarioBasico + totalHorasExtra

    val auxilioTransporte =
        if (salarioBasico <= TOPE_AUXILIO && !transporteEmpresa) AUXILIO_TRANSPORTE else 0.0

    val totalDevengado = ibc + auxilioTransporte

    val aporteSalud = ibc * PORCENTAJE_SALUD
    val aportePension = ibc * PORCENTAJE_PENSION
    val fondoSolidaridad = if (ibc >= TOPE_SOLIDARIDAD) ibc * PORCENTAJE_SOLIDARIDAD else 0.0
    val totalDeducciones = aporteSalud + aportePension + fondoSolidaridad

    val salarioNeto = totalDevengado - totalDeducciones

    return ResultadoNomina(
        valorHora = valorHora,
        salarioBasico = salarioBasico,
        totalHorasExtra = totalHorasExtra,
        auxilioTransporte = auxilioTransporte,
        totalDevengado = totalDevengado,
        aporteSalud = aporteSalud,
        aportePension = aportePension,
        fondoSolidaridad = fondoSolidaridad,
        totalDeducciones = totalDeducciones,
        salarioNeto = salarioNeto,
        rango = clasificarRango(salarioBasico)
    )
}
