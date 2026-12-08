package com.example.data.local

import com.example.data.model.AccessLog
import com.example.data.model.Classroom
import com.example.data.model.TicketMessage
import com.example.data.model.UfpelUser

object SeedData {
  fun getInitialUsers(): List<UfpelUser> = listOf(
    UfpelUser(
      matriculaOrSiape = "20210045",
      name = "Lucas Martins Silveira",
      bond = "Discente",
      courseOrDept = "Engenharia de Computação",
      email = "lucas.silveira@ufpel.edu.br",
      status = "Ativo",
      avatarColorHex = "#0284C7"
    ),
    UfpelUser(
      matriculaOrSiape = "20220118",
      name = "Beatriz Helena Dornelles",
      bond = "Discente",
      courseOrDept = "Engenharia Civil",
      email = "beatriz.dornelles@ufpel.edu.br",
      status = "Ativo",
      avatarColorHex = "#8B5CF6"
    ),
    UfpelUser(
      matriculaOrSiape = "20230554",
      name = "Guilherme Furtado Ramos",
      bond = "Discente",
      courseOrDept = "Engenharia Mecânica",
      email = "guilherme.ramos@ufpel.edu.br",
      status = "Ativo",
      avatarColorHex = "#059669"
    ),
    UfpelUser(
      matriculaOrSiape = "20240092",
      name = "Camila Nogueira Lima",
      bond = "Discente",
      courseOrDept = "Engenharia de Produção",
      email = "camila.lima@ufpel.edu.br",
      status = "Ativo",
      avatarColorHex = "#EC4899"
    ),
    UfpelUser(
      matriculaOrSiape = "20200881",
      name = "Mateus Castro Pereira",
      bond = "Discente",
      courseOrDept = "Engenharia Ambiental e Sanitária",
      email = "mateus.castro@ufpel.edu.br",
      status = "Ativo",
      avatarColorHex = "#10B981"
    ),
    UfpelUser(
      matriculaOrSiape = "20250011",
      name = "Juliana Vaz Correa",
      bond = "Discente",
      courseOrDept = "Engenharia Hídrica",
      email = "juliana.correa@ufpel.edu.br",
      status = "Ativo",
      avatarColorHex = "#3B82F6"
    ),
    UfpelUser(
      matriculaOrSiape = "20190332",
      name = "Rodrigo Soares Fontoura",
      bond = "Discente",
      courseOrDept = "Engenharia Industrial Madeireira",
      email = "rodrigo.fontoura@ufpel.edu.br",
      status = "Trancado",
      avatarColorHex = "#F59E0B"
    ),
    UfpelUser(
      matriculaOrSiape = "1894521",
      name = "Prof. Dr. Ricardo Silva",
      bond = "Docente",
      courseOrDept = "Engenharia de Computação",
      email = "ricardo.silva@ufpel.edu.br",
      status = "Ativo",
      avatarColorHex = "#0F766E"
    ),
    UfpelUser(
      matriculaOrSiape = "2309114",
      name = "Profa. Dra. Mariana Albrecht",
      bond = "Docente",
      courseOrDept = "Engenharia Civil",
      email = "mariana.albrecht@ufpel.edu.br",
      status = "Ativo",
      avatarColorHex = "#7C3AED"
    ),
    UfpelUser(
      matriculaOrSiape = "1552890",
      name = "Prof. Dr. Fernando Knorr",
      bond = "Docente",
      courseOrDept = "Engenharia Mecânica",
      email = "fernando.knorr@ufpel.edu.br",
      status = "Ativo",
      avatarColorHex = "#D97706"
    ),
    UfpelUser(
      matriculaOrSiape = "3102450",
      name = "Profa. Dra. Simone Caldas",
      bond = "Docente",
      courseOrDept = "Engenharia de Computação",
      email = "simone.caldas@ufpel.edu.br",
      status = "Ativo",
      avatarColorHex = "#2563EB"
    ),
    UfpelUser(
      matriculaOrSiape = "1203498",
      name = "Cláudio Antunes (Portaria Cotada)",
      bond = "Técnico-Administrativo",
      courseOrDept = "Secretaria Integrada CEng",
      email = "claudio.antunes@ufpel.edu.br",
      status = "Ativo",
      avatarColorHex = "#4B5563"
    ),
    UfpelUser(
      matriculaOrSiape = "2901344",
      name = "Renata Vargas (Técnica Lab TI)",
      bond = "Técnico-Administrativo",
      courseOrDept = "Laboratórios CEng",
      email = "renata.vargas@ufpel.edu.br",
      status = "Ativo",
      avatarColorHex = "#6366F1"
    )
  )

  fun getInitialClassrooms(): List<Classroom> = listOf(
    Classroom(
      code = "Sala 101",
      name = "Auditório Cotada",
      floor = "Térreo",
      capacity = 90,
      currentOccupancy = 64,
      isOccupied = true,
      currentLeader = "Prof. Dr. Ricardo Silva",
      subject = "Seminário Integrador CEng",
      startTime = "08:30",
      endTime = "11:30"
    ),
    Classroom(
      code = "Sala 102",
      name = "Sala Teórica Multiuso",
      floor = "Térreo",
      capacity = 45,
      currentOccupancy = 0,
      isOccupied = false,
      currentLeader = "",
      subject = "",
      startTime = "",
      endTime = ""
    ),
    Classroom(
      code = "Lab 201",
      name = "Lab. Computação CEng",
      floor = "1º Andar",
      capacity = 35,
      currentOccupancy = 28,
      isOccupied = true,
      currentLeader = "Profa. Dra. Simone Caldas",
      subject = "Sistemas Embarcados & IoT",
      startTime = "09:00",
      endTime = "12:00"
    ),
    Classroom(
      code = "Lab 202",
      name = "Lab. Eletrônica Digital",
      floor = "1º Andar",
      capacity = 30,
      currentOccupancy = 0,
      isOccupied = false,
      currentLeader = "",
      subject = "",
      startTime = "",
      endTime = ""
    ),
    Classroom(
      code = "Sala 301",
      name = "Lab. Materiais & Resistência",
      floor = "2º Andar",
      capacity = 32,
      currentOccupancy = 24,
      isOccupied = true,
      currentLeader = "Profa. Dra. Mariana Albrecht",
      subject = "Estruturas de Concreto II",
      startTime = "10:00",
      endTime = "12:00"
    ),
    Classroom(
      code = "Sala 302",
      name = "Sala de Estudos & TCC",
      floor = "2º Andar",
      capacity = 25,
      currentOccupancy = 9,
      isOccupied = true,
      currentLeader = "Grupo Pesquisa GEDIC",
      subject = "Desenvolvimento de Protótipos",
      startTime = "08:00",
      endTime = "18:00"
    ),
    Classroom(
      code = "Lab 401",
      name = "Lab. Mecatrônica & Robótica",
      floor = "3º Andar",
      capacity = 28,
      currentOccupancy = 0,
      isOccupied = false,
      currentLeader = "",
      subject = "",
      startTime = "",
      endTime = ""
    ),
    Classroom(
      code = "Lab 402",
      name = "Sala de Modelagem 3D & CAD",
      floor = "3º Andar",
      capacity = 30,
      currentOccupancy = 19,
      isOccupied = true,
      currentLeader = "Prof. Dr. Fernando Knorr",
      subject = "Desenho Técnico Avançado",
      startTime = "10:30",
      endTime = "12:30"
    )
  )

  fun getInitialLogs(): List<AccessLog> {
    val now = System.currentTimeMillis()
    return listOf(
      AccessLog(
        matriculaOrSiape = "20210045",
        userName = "Lucas Martins Silveira",
        bond = "Discente",
        courseOrDept = "Engenharia de Computação",
        granted = true,
        reason = "Acesso Autorizado - Vínculo Regular",
        doorName = "Catraca Principal - Prédio Cotada",
        timestamp = now - (3 * 60 * 1000)
      ),
      AccessLog(
        matriculaOrSiape = "1894521",
        userName = "Prof. Dr. Ricardo Silva",
        bond = "Docente",
        courseOrDept = "Engenharia de Computação",
        granted = true,
        reason = "Acesso Autorizado - Docente Ativo",
        doorName = "Catraca Principal - Prédio Cotada",
        timestamp = now - (15 * 60 * 1000)
      ),
      AccessLog(
        matriculaOrSiape = "20190332",
        userName = "Rodrigo Soares Fontoura",
        bond = "Discente",
        courseOrDept = "Engenharia Industrial Madeireira",
        granted = false,
        reason = "Acesso Negado: Matrícula com status Trancado",
        doorName = "Catraca Principal - Prédio Cotada",
        timestamp = now - (32 * 60 * 1000)
      ),
      AccessLog(
        matriculaOrSiape = "20220118",
        userName = "Beatriz Helena Dornelles",
        bond = "Discente",
        courseOrDept = "Engenharia Civil",
        granted = true,
        reason = "Acesso Autorizado - Vínculo Regular",
        doorName = "Catraca Principal - Prédio Cotada",
        timestamp = now - (48 * 60 * 1000)
      ),
      AccessLog(
        matriculaOrSiape = "99990001",
        userName = "Não Identificado",
        bond = "Desconhecido",
        courseOrDept = "N/D",
        granted = false,
        reason = "Acesso Negado: Código não localizado no Cobalto/UFPel",
        doorName = "Catraca Principal - Prédio Cotada",
        timestamp = now - (70 * 60 * 1000)
      )
    )
  }

  fun getInitialTickets(): List<TicketMessage> {
    val now = System.currentTimeMillis()
    return listOf(
      TicketMessage(
        protocol = "DIR-2026-001",
        senderName = "Lucas Martins Silveira",
        senderMatricula = "20210045",
        senderEmail = "lucas.silveira@ufpel.edu.br",
        subject = "Acesso Noturno ao Lab 201 - Robótica CEng",
        urgency = "Média",
        message = "Prezada Direção do CEng, solicitamos autorização de permanência dos alunos do projeto Robô CEng no Lab 201 até às 21h30 nesta quinta-feira para montagem do circuito de controle.",
        status = "Respondido",
        adminResponse = "Autorização deferida pela Direção. A portaria do Prédio Cotada e os vigilantes do turno noturno foram notificados.",
        timestamp = now - (86400000L * 2)
      ),
      TicketMessage(
        protocol = "DIR-2026-002",
        senderName = "Profa. Dra. Mariana Albrecht",
        senderMatricula = "2309114",
        senderEmail = "mariana.albrecht@ufpel.edu.br",
        subject = "Manutenção no Ar-Condicionado Sala 301",
        urgency = "Alta",
        message = "O aparelho de climatização da Sala 301 (Lab. Materiais) desliga sozinho após 10 minutos de uso e exibe código de erro E4. Sala em uso diário para ensaios.",
        status = "Em Análise",
        adminResponse = "Chamado técnico encaminhado à SEPLAN / Núcleo de Manutenção Predial UFPel. Previsão de vistoria até amanhã às 14h.",
        timestamp = now - (86400000L)
      )
    )
  }
}
