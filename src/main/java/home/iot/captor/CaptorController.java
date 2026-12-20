package home.iot.captor;

import java.net.InetAddress;
import java.net.UnknownHostException;

import org.apache.ibatis.session.SqlSession;
import org.slf4j.Logger;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.bind.annotation.ResponseStatus;

import home.iot.captor.subscription.SubscriptionNotifier;
import home.iot.db.dao.CaptorDao;
import home.iot.db.dao.CaptorHistoryDao;
import home.iot.db.dao.CaptorSubscriptionDao;
import home.iot.db.dbo.CaptorSubscription;
import jakarta.servlet.http.HttpServletRequest;

@Controller
public class CaptorController {

	@Autowired
	private Logger logger;

	@Autowired
	private SqlSession session;

	@Autowired
	private SubscriptionNotifier notifier;

	@PutMapping(path = "/captor/{id}")
	@ResponseStatus(value = HttpStatus.ACCEPTED)
	public void update(@PathVariable("id") int id, @RequestBody() String value) {
		logger.info("Receive " + id + " : " + value);
		CaptorDao dao = session.getMapper(CaptorDao.class);
		dao.insertValue(id, value);
		dao.updateLastValue(id, value);
		session.commit();
		notifier.notify(id);
	}

	@GetMapping(path = "/captor/{id}")
	@ResponseBody
	@ResponseStatus(value = HttpStatus.ACCEPTED)
	public String read(@PathVariable("id") int id) {
		return session.getMapper(CaptorDao.class).read(id).getLastValue();
	}

	@GetMapping(path = "/captor/today/max/{id}")
	@ResponseBody
	@ResponseStatus(value = HttpStatus.ACCEPTED)
	public String readTodayMax(@PathVariable("id") int id) {
		return session.getMapper(CaptorHistoryDao.class).readMax(id).getValue();
	}

	@GetMapping(path = "/captor/today/min/{id}")
	@ResponseBody
	@ResponseStatus(value = HttpStatus.ACCEPTED)
	public String readTodayMin(@PathVariable("id") int id) {
		return session.getMapper(CaptorHistoryDao.class).readMin(id).getValue();
	}

	@PostMapping(path = "/captor/{id}/register")
	@ResponseBody
	@ResponseStatus(value = HttpStatus.ACCEPTED)
	public String addSub(@PathVariable("id") int id, HttpServletRequest req) {
		CaptorSubscriptionDao dao = session.getMapper(CaptorSubscriptionDao.class);
		CaptorSubscription subscription = CaptorSubscription
				.builder()
				.captorId(id)
				.host(req.getRemoteAddr())
				.hostname(retreiveHostname(req))
				.build();
		logger.info("Register Subscription " + id + " : " + req.getRemoteAddr());
		dao.register(subscription);
		session.commit();
		notifier.notify(id);
		return "OK";
	}

	private String retreiveHostname(HttpServletRequest req) {
		try {
			InetAddress inetAddress = InetAddress.getByName(req.getRemoteAddr());
			return inetAddress.getHostName();
		} catch (UnknownHostException e) {
			return req.getRemoteHost();
		}
	}

}
